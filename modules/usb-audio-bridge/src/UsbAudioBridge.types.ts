export type AudioEndpointDirection = "input" | "output" | "duplex";
export type AudioEndpointTransport = "usb" | "bluetooth" | "wired" | "built-in" | "other";

export type NativeAudioEndpoint = {
  id: number;
  name: string;
  direction: AudioEndpointDirection;
  transport: AudioEndpointTransport;
  isUsbAudio: boolean;
  sampleRates: number[];
  channelCounts: number[];
  encodings: string[];
};

export type NativeBridgeStatus = {
  isRunning: boolean;
  inputId: number | null;
  outputId: number | null;
  sampleRate: number | null;
  errorMessage: string | null;
};

export type UsbAudioBridgeModuleEvents = {};

/** Mantido para compatibilidade com os arquivos de demonstração gerados pelo Expo. */
export type UsbAudioBridgeViewProps = {
  url: string;
  onLoad: (event: { nativeEvent: { url: string } }) => void;
  style?: unknown;
};
