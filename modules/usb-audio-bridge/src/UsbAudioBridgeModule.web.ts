import { NativeModule, registerWebModule } from "expo";

import type { NativeAudioEndpoint, NativeBridgeStatus, UsbAudioBridgeModuleEvents } from "./UsbAudioBridge.types";

class UsbAudioBridgeModule extends NativeModule<UsbAudioBridgeModuleEvents> {
  async listAudioDevicesAsync(): Promise<NativeAudioEndpoint[]> {
    return [];
  }

  async getBridgeStatusAsync(): Promise<NativeBridgeStatus> {
    return { isRunning: false, inputId: null, outputId: null, sampleRate: null, errorMessage: null };
  }

  async startBridgeAsync(): Promise<{ accepted: boolean }> {
    return { accepted: false };
  }

  async stopBridgeAsync(): Promise<NativeBridgeStatus> {
    return this.getBridgeStatusAsync();
  }
}

export default registerWebModule(UsbAudioBridgeModule, "UsbAudioBridge");
