import { requestRecordingPermissionsAsync } from "expo-audio";
import { activateKeepAwakeAsync, deactivateKeepAwake } from "expo-keep-awake";
import {
  AppState,
  type AppStateStatus,
  Platform,
} from "react-native";
import {
  createContext,
  type PropsWithChildren,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
} from "react";

import {
  DEFAULT_BRIDGE_SETTINGS,
  DEFAULT_BRIDGE_STATUS,
  type AudioEndpoint,
  type BridgeLifecycle,
  type BridgeSettings,
  type BridgeStatus,
  type UsbAudioDevice,
} from "./models";
import { createAudioRoute, getPhysicalOutputs, getUsbInputs, selectAvailableEndpoint } from "./routing";
import { loadBridgeSettings, normalizeBridgeSettings, saveBridgeSettings } from "./storage";
import {
  getNativeBridgeStatus,
  hasNativeUsbAudioBridge,
  listPhysicalAudioDevices,
  startNativeBridge,
  stopNativeBridge,
} from "./usb-native";

interface BridgeContextValue {
  settings: BridgeSettings;
  endpoints: AudioEndpoint[];
  usbDevice: UsbAudioDevice;
  bridgeStatus: BridgeStatus;
  lifecycle: BridgeLifecycle;
  route: ReturnType<typeof createAudioRoute>;
  isReady: boolean;
  isNativeAvailable: boolean;
  errorMessage: string | null;
  updateSettings: (patch: Partial<BridgeSettings>) => void;
  refreshDevices: () => Promise<void>;
  startBridge: () => Promise<void>;
  stopBridge: () => Promise<void>;
  clearError: () => void;
}

const BridgeContext = createContext<BridgeContextValue | null>(null);
const KEEP_AWAKE_TAG = "usb-audio-bridge-session";

function toUsbStatus(endpoints: AudioEndpoint[], isNativeAvailable: boolean): UsbAudioDevice {
  const usbInputs = getUsbInputs(endpoints);
  const firstUsb = usbInputs[0];
  if (!isNativeAvailable) {
    return {
      availability: "unavailable",
      name: null,
      manufacturer: null,
      detail: "A pré-visualização não acessa USB Host. Instale a build Android 0.0.2 para reconhecer interfaces USB Audio Class.",
      hasPermission: false,
    };
  }
  if (!firstUsb) {
    return {
      availability: "unavailable",
      name: null,
      manufacturer: null,
      detail: "Nenhuma interface USB de áudio com entrada foi encontrada. Conecte um dispositivo USB Audio Class compatível e atualize.",
      hasPermission: true,
    };
  }
  return {
    availability: "ready",
    name: firstUsb.name,
    manufacturer: "USB Audio Class",
    detail: `${usbInputs.length} entrada(s) USB detectada(s). Selecione a rota física desejada na aba Rotas.`,
    hasPermission: true,
  };
}

export function BridgeProvider({ children }: PropsWithChildren) {
  const isNativeAvailable = hasNativeUsbAudioBridge();
  const [settings, setSettings] = useState<BridgeSettings>(DEFAULT_BRIDGE_SETTINGS);
  const [endpoints, setEndpoints] = useState<AudioEndpoint[]>([]);
  const [usbDevice, setUsbDevice] = useState<UsbAudioDevice>(() => toUsbStatus([], isNativeAvailable));
  const [bridgeStatus, setBridgeStatus] = useState<BridgeStatus>(DEFAULT_BRIDGE_STATUS);
  const [lifecycle, setLifecycle] = useState<BridgeLifecycle>("idle");
  const [isReady, setIsReady] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    let mounted = true;
    void loadBridgeSettings().then((stored) => {
      if (mounted) {
        setSettings(stored);
        setIsReady(true);
      }
    });
    return () => { mounted = false; };
  }, []);

  const updateSettings = useCallback((patch: Partial<BridgeSettings>) => {
    setSettings((current) => {
      const next = normalizeBridgeSettings({ ...current, ...patch });
      void saveBridgeSettings(next);
      return next;
    });
  }, []);

  const refreshDevices = useCallback(async () => {
    setUsbDevice((current) => ({ ...current, availability: "checking", detail: "Consultando dispositivos físicos de áudio…" }));
    try {
      const [nextEndpoints, nextStatus] = await Promise.all([
        listPhysicalAudioDevices(),
        getNativeBridgeStatus(),
      ]);
      setEndpoints(nextEndpoints);
      setBridgeStatus(nextStatus);
      setLifecycle(nextStatus.isRunning ? "running" : "idle");
      setUsbDevice(toUsbStatus(nextEndpoints, isNativeAvailable));

      setSettings((current) => {
        const defaultInput = selectAvailableEndpoint(getUsbInputs(nextEndpoints), current.selectedInputId);
        const defaultOutput = selectAvailableEndpoint(getPhysicalOutputs(nextEndpoints), current.selectedOutputId);
        const next = normalizeBridgeSettings({
          ...current,
          selectedInputId: defaultInput?.id ?? null,
          selectedOutputId: defaultOutput?.id ?? null,
        });
        void saveBridgeSettings(next);
        return next;
      });
    } catch (error) {
      setLifecycle("error");
      setErrorMessage(error instanceof Error ? error.message : "Não foi possível consultar os dispositivos de áudio.");
      setUsbDevice((current) => ({ ...current, availability: "error", detail: "A consulta de dispositivos de áudio falhou. Atualize novamente." }));
    }
  }, [isNativeAvailable]);

  useEffect(() => {
    if (isReady) void refreshDevices();
  }, [isReady, refreshDevices]);

  useEffect(() => {
    const subscription = AppState.addEventListener("change", (state: AppStateStatus) => {
      if (state === "active") void refreshDevices();
    });
    return () => subscription.remove();
  }, [refreshDevices]);

  const route = useMemo(() => createAudioRoute(endpoints, settings), [endpoints, settings]);

  const startBridge = useCallback(async () => {
    if (lifecycle === "running" || lifecycle === "preparing") return;
    try {
      setErrorMessage(null);
      setLifecycle("preparing");
      const permission = await requestRecordingPermissionsAsync();
      if (!permission.granted) throw new Error("A permissão de microfone é necessária para encaminhar a entrada USB em segundo plano.");

      const input = selectAvailableEndpoint(getUsbInputs(endpoints), settings.selectedInputId);
      const output = selectAvailableEndpoint(getPhysicalOutputs(endpoints), settings.selectedOutputId);
      if (!input || !output) throw new Error("Selecione uma entrada USB e uma saída física antes de iniciar a ponte.");
      await startNativeBridge(input.id, output.id, Number(settings.sampleRate), settings.inputGain);
      const status: BridgeStatus = {
        isRunning: true,
        isForegroundService: Platform.OS === "android",
        inputId: input.id,
        outputId: output.id,
        sampleRate: Number(settings.sampleRate),
        errorMessage: null,
      };
      setBridgeStatus(status);
      setLifecycle("running");
    } catch (error) {
      setLifecycle("error");
      setErrorMessage(error instanceof Error ? error.message : "Não foi possível iniciar a ponte USB.");
    }
  }, [endpoints, lifecycle, settings]);

  const stopBridge = useCallback(async () => {
    if (lifecycle !== "running" && !bridgeStatus.isRunning) return;
    try {
      setLifecycle("stopping");
      const status = await stopNativeBridge();
      setBridgeStatus(status);
      setLifecycle("idle");
    } catch (error) {
      setLifecycle("error");
      setErrorMessage(error instanceof Error ? error.message : "Não foi possível encerrar a ponte USB.");
    }
  }, [bridgeStatus.isRunning, lifecycle]);

  useEffect(() => {
    if (lifecycle !== "running" || !settings.keepScreenAwake || Platform.OS === "web") return;
    void activateKeepAwakeAsync(KEEP_AWAKE_TAG);
    return () => { void deactivateKeepAwake(KEEP_AWAKE_TAG); };
  }, [lifecycle, settings.keepScreenAwake]);

  const value = useMemo<BridgeContextValue>(() => ({
    settings,
    endpoints,
    usbDevice,
    bridgeStatus,
    lifecycle,
    route,
    isReady,
    isNativeAvailable,
    errorMessage,
    updateSettings,
    refreshDevices,
    startBridge,
    stopBridge,
    clearError: () => setErrorMessage(null),
  }), [
    bridgeStatus,
    endpoints,
    errorMessage,
    isNativeAvailable,
    isReady,
    lifecycle,
    refreshDevices,
    route,
    settings,
    startBridge,
    stopBridge,
    updateSettings,
    usbDevice,
  ]);

  return <BridgeContext.Provider value={value}>{children}</BridgeContext.Provider>;
}

export function useBridge(): BridgeContextValue {
  const context = useContext(BridgeContext);
  if (!context) throw new Error("useBridge deve ser usado dentro de BridgeProvider.");
  return context;
}
