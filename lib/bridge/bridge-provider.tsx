import {
  RecordingPresets,
  requestRecordingPermissionsAsync,
  setAudioModeAsync,
  useAudioRecorder,
  useAudioRecorderState,
} from "expo-audio";
import { activateKeepAwakeAsync, deactivateKeepAwake } from "expo-keep-awake";
import {
  createContext,
  type PropsWithChildren,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
} from "react";
import { Platform } from "react-native";

import {
  DEFAULT_AUDIO_ROUTE,
  DEFAULT_BRIDGE_SETTINGS,
  UNSUPPORTED_USB_DEVICE,
  type AudioRoute,
  type BridgeLifecycle,
  type BridgeSettings,
  type UsbAudioDevice,
} from "./models";
import { loadBridgeSettings, normalizeBridgeSettings, saveBridgeSettings } from "./storage";
import { inspectUsbAudioDevice } from "./usb-native";

interface BridgeContextValue {
  settings: BridgeSettings;
  route: AudioRoute;
  usbDevice: UsbAudioDevice;
  lifecycle: BridgeLifecycle;
  isReady: boolean;
  lastRecordingUri: string | null;
  errorMessage: string | null;
  updateSettings: (patch: Partial<BridgeSettings>) => void;
  inspectDevice: () => Promise<void>;
  startMonitoring: () => Promise<void>;
  stopMonitoring: () => Promise<void>;
  clearError: () => void;
}

const BridgeContext = createContext<BridgeContextValue | null>(null);
const KEEP_AWAKE_TAG = "usb-audio-bridge-session";

export function BridgeProvider({ children }: PropsWithChildren) {
  const recorder = useAudioRecorder(RecordingPresets.HIGH_QUALITY);
  const recorderState = useAudioRecorderState(recorder);
  const [settings, setSettings] = useState<BridgeSettings>(DEFAULT_BRIDGE_SETTINGS);
  const [usbDevice, setUsbDevice] = useState<UsbAudioDevice>(UNSUPPORTED_USB_DEVICE);
  const [lifecycle, setLifecycle] = useState<BridgeLifecycle>("idle");
  const [isReady, setIsReady] = useState(false);
  const [lastRecordingUri, setLastRecordingUri] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  useEffect(() => {
    let mounted = true;
    void loadBridgeSettings().then((stored) => {
      if (mounted) {
        setSettings(stored);
        setIsReady(true);
      }
    });
    return () => {
      mounted = false;
    };
  }, []);

  const updateSettings = useCallback((patch: Partial<BridgeSettings>) => {
    setSettings((current) => {
      const next = normalizeBridgeSettings({ ...current, ...patch });
      void saveBridgeSettings(next);
      return next;
    });
  }, []);

  const inspectDevice = useCallback(async () => {
    setUsbDevice((current) => ({ ...current, availability: "checking", detail: "Consultando a integração USB do dispositivo…" }));
    const device = await inspectUsbAudioDevice();
    setUsbDevice(device);
  }, []);

  const startMonitoring = useCallback(async () => {
    if (lifecycle === "recording" || lifecycle === "preparing") return;

    try {
      setErrorMessage(null);
      setLifecycle("preparing");
      const permission = await requestRecordingPermissionsAsync();
      if (!permission.granted) {
        throw new Error("A permissão de microfone é necessária para o monitoramento local.");
      }

      await setAudioModeAsync({ playsInSilentMode: true, allowsRecording: true });
      await recorder.prepareToRecordAsync();
      recorder.record();
      setLifecycle("recording");
    } catch (error) {
      setLifecycle("error");
      setErrorMessage(error instanceof Error ? error.message : "Não foi possível iniciar o monitoramento local.");
    }
  }, [lifecycle, recorder]);

  const stopMonitoring = useCallback(async () => {
    if (lifecycle !== "recording" && !recorderState.isRecording) return;

    try {
      setLifecycle("stopping");
      await recorder.stop();
      setLastRecordingUri(recorder.uri ?? null);
      setLifecycle("idle");
    } catch (error) {
      setLifecycle("error");
      setErrorMessage(error instanceof Error ? error.message : "Não foi possível encerrar o monitoramento.");
    }
  }, [lifecycle, recorder, recorderState.isRecording]);

  const isMonitoring = lifecycle === "recording";
  useEffect(() => {
    if (!isMonitoring || !settings.keepScreenAwake || Platform.OS === "web") return;
    void activateKeepAwakeAsync(KEEP_AWAKE_TAG);
    return () => {
      void deactivateKeepAwake(KEEP_AWAKE_TAG);
    };
  }, [isMonitoring, settings.keepScreenAwake]);

  const value = useMemo<BridgeContextValue>(() => ({
    settings,
    route: DEFAULT_AUDIO_ROUTE,
    usbDevice,
    lifecycle,
    isReady,
    lastRecordingUri,
    errorMessage,
    updateSettings,
    inspectDevice,
    startMonitoring,
    stopMonitoring,
    clearError: () => setErrorMessage(null),
  }), [
    errorMessage,
    inspectDevice,
    isReady,
    lastRecordingUri,
    lifecycle,
    settings,
    startMonitoring,
    stopMonitoring,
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
