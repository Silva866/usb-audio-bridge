import UsbAudioBridgeModule from "../../modules/usb-audio-bridge";
import { Platform } from "react-native";

import {
  DEFAULT_BRIDGE_STATUS,
  type AudioEndpoint,
  type BridgeStatus,
} from "./models";

export function hasNativeUsbAudioBridge(): boolean {
  return Platform.OS === "android" && UsbAudioBridgeModule !== null;
}

export async function listPhysicalAudioDevices(): Promise<AudioEndpoint[]> {
  if (!hasNativeUsbAudioBridge()) return [];
  return UsbAudioBridgeModule!.listAudioDevicesAsync();
}

export async function getNativeBridgeStatus(): Promise<BridgeStatus> {
  if (!hasNativeUsbAudioBridge()) return DEFAULT_BRIDGE_STATUS;
  const status = await UsbAudioBridgeModule!.getBridgeStatusAsync();
  return { ...status, isForegroundService: status.isRunning };
}

export async function startNativeBridge(inputId: number, outputId: number, sampleRate: number, inputGain: number): Promise<void> {
  if (!hasNativeUsbAudioBridge()) {
    throw new Error("A ponte USB requer a build Android 0.0.2; ela não está disponível na pré-visualização web ou no Expo Go.");
  }
  await UsbAudioBridgeModule!.startBridgeAsync(inputId, outputId, sampleRate, inputGain);
}

export async function stopNativeBridge(): Promise<BridgeStatus> {
  if (!hasNativeUsbAudioBridge()) return DEFAULT_BRIDGE_STATUS;
  const status = await UsbAudioBridgeModule!.stopBridgeAsync();
  return { ...status, isForegroundService: status.isRunning };
}
