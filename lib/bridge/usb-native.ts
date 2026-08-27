import { NativeModules, Platform } from "react-native";

import { UNSUPPORTED_USB_DEVICE, type UsbAudioDevice } from "./models";

type UsbAudioBridgeNativeModule = {
  getUsbAudioDevice: () => Promise<UsbAudioDevice>;
};

/**
 * Ponto de integração para uma implementação Android baseada em UsbManager.
 * Em Expo Go e na pré-visualização web, o módulo não existe e o aplicativo
 * retorna um estado explícito em vez de inventar um dispositivo conectado.
 */
export async function inspectUsbAudioDevice(): Promise<UsbAudioDevice> {
  if (Platform.OS === "web") {
    return {
      ...UNSUPPORTED_USB_DEVICE,
      detail: "A pré-visualização web não possui acesso ao USB Host do Android. Instale uma build Android com o módulo nativo para verificar o VD-F9.",
    };
  }

  const nativeModule = NativeModules.UsbAudioBridge as UsbAudioBridgeNativeModule | undefined;
  if (!nativeModule?.getUsbAudioDevice) return UNSUPPORTED_USB_DEVICE;

  try {
    return await nativeModule.getUsbAudioDevice();
  } catch {
    return {
      ...UNSUPPORTED_USB_DEVICE,
      availability: "error",
      detail: "Não foi possível consultar o dispositivo USB. Desconecte e conecte o equipamento novamente antes de tentar outra vez.",
    };
  }
}
