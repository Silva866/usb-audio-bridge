import { type NativeModule, requireOptionalNativeModule } from "expo";

import type {
  NativeAudioEndpoint,
  NativeBridgeStatus,
  UsbAudioBridgeModuleEvents,
} from "./UsbAudioBridge.types";

export interface UsbAudioBridgeNativeModule extends NativeModule<UsbAudioBridgeModuleEvents> {
  listAudioDevicesAsync(): Promise<NativeAudioEndpoint[]>;
  getBridgeStatusAsync(): Promise<NativeBridgeStatus>;
  startBridgeAsync(inputId: number, outputId: number, sampleRate: number, inputGain: number): Promise<{ accepted: boolean }>;
  stopBridgeAsync(): Promise<NativeBridgeStatus>;
}

export default requireOptionalNativeModule<UsbAudioBridgeNativeModule>("UsbAudioBridge");
