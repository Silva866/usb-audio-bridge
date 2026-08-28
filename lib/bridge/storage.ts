import AsyncStorage from "@react-native-async-storage/async-storage";

import { DEFAULT_BRIDGE_SETTINGS, type BridgeSettings } from "./models";

const SETTINGS_KEY = "usb-audio-bridge/settings/v2";

function normalizeDeviceId(value: unknown): number | null {
  return typeof value === "number" && Number.isInteger(value) && value >= 0 ? value : null;
}

export function normalizeBridgeSettings(input: Partial<BridgeSettings>): BridgeSettings {
  const gain = typeof input.inputGain === "number" && Number.isFinite(input.inputGain)
    ? Math.round(Math.min(100, Math.max(0, input.inputGain)))
    : DEFAULT_BRIDGE_SETTINGS.inputGain;

  return {
    sampleRate: input.sampleRate === "44100" ? "44100" : "48000",
    bitDepth: input.bitDepth === "24-bit PCM" ? "24-bit PCM" : "16-bit PCM",
    channels: input.channels === "Mono" ? "Mono" : "Stereo",
    inputGain: gain,
    autoStart: Boolean(input.autoStart),
    monitorOutput: input.monitorOutput ?? DEFAULT_BRIDGE_SETTINGS.monitorOutput,
    keepScreenAwake: input.keepScreenAwake ?? DEFAULT_BRIDGE_SETTINGS.keepScreenAwake,
    selectedInputId: normalizeDeviceId(input.selectedInputId),
    selectedOutputId: normalizeDeviceId(input.selectedOutputId),
  };
}

export async function loadBridgeSettings(): Promise<BridgeSettings> {
  try {
    const saved = await AsyncStorage.getItem(SETTINGS_KEY);
    if (!saved) return DEFAULT_BRIDGE_SETTINGS;
    return normalizeBridgeSettings(JSON.parse(saved) as Partial<BridgeSettings>);
  } catch {
    return DEFAULT_BRIDGE_SETTINGS;
  }
}

export async function saveBridgeSettings(settings: BridgeSettings): Promise<void> {
  await AsyncStorage.setItem(SETTINGS_KEY, JSON.stringify(settings));
}
