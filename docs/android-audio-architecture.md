# Base técnica Android — USB Audio Bridge 0.0.2

## Descoberta de hardware

O módulo Android deve usar `AudioManager.getDevices()` e filtrar `AudioDeviceInfo.TYPE_USB_DEVICE`, `TYPE_USB_HEADSET` e `TYPE_USB_ACCESSORY`. Cada `AudioDeviceInfo` informa se é fonte ou destino, identificador, nome de produto, taxas de amostragem, canais e codificações compatíveis. A comunicação USB de baixo nível requer permissão pelo `UsbManager` quando aplicável.

Fonte: [Android Developers — AudioDeviceInfo](https://developer.android.com/reference/android/media/AudioDeviceInfo).

## Ponte de áudio em segundo plano

Uma sessão iniciada pela pessoa usuária pode continuar com um serviço Android em primeiro plano, com notificação permanente. Para Android 14 ou superior, o manifesto deve declarar os tipos apropriados e as permissões correspondentes. Para uma ponte USB com captura, os tipos relevantes são `connectedDevice` e `microphone`; a captura exige `RECORD_AUDIO`, e a conexão USB atende ao pré-requisito de `UsbManager.requestPermission()`.

Fonte: [Android Developers — Foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types).

## Limite de roteamento entre aplicativos

Aplicativos comuns não podem receber simultaneamente a mesma entrada de áudio de forma garantida. Quando dois aplicativos comuns capturam áudio, o Android pode entregar sinal a um e silêncio ao outro, conforme prioridade de interface, serviço em primeiro plano e sensibilidade da fonte. Portanto, a versão 0.0.2 seleciona somente dispositivos físicos de entrada e saída para a ponte; ela não promete criar um microfone virtual nem injetar áudio em aplicativos arbitrários.

Fonte: [Android Developers — Sharing audio input](https://developer.android.com/media/platform/sharing-audio-input).

## Integração Expo local

O Expo descobre módulos locais dentro de `modules/` e registra as classes Android declaradas em `expo-module.config.json`. Operações de E/S e acesso a hardware devem ser expostas como `AsyncFunction` para não bloquear a execução JavaScript.

Fontes: [Expo — Get started with Expo Modules API](https://docs.expo.dev/modules/get-started/), [Expo — expo-module.config.json](https://docs.expo.dev/modules/module-config/), [Expo — Module API](https://docs.expo.dev/modules/module-api/).
