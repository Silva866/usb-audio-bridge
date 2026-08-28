export type SampleRate = "44100" | "48000";
export type BitDepth = "16-bit PCM" | "24-bit PCM";
export type ChannelMode = "Stereo" | "Mono";
export type BridgeLifecycle = "idle" | "preparing" | "running" | "stopping" | "error";
export type UsbAvailability = "checking" | "ready" | "unavailable" | "error";
export type AudioEndpointDirection = "input" | "output" | "duplex";
export type AudioEndpointTransport = "usb" | "bluetooth" | "wired" | "built-in" | "other";

export interface BridgeSettings {
  sampleRate: SampleRate;
  bitDepth: BitDepth;
  channels: ChannelMode;
  inputGain: number;
  autoStart: boolean;
  monitorOutput: boolean;
  keepScreenAwake: boolean;
  selectedInputId: number | null;
  selectedOutputId: number | null;
}

export interface AudioEndpoint {
  id: number;
  name: string;
  direction: AudioEndpointDirection;
  transport: AudioEndpointTransport;
  isUsbAudio: boolean;
  sampleRates: number[];
  channelCounts: number[];
  encodings: string[];
}

export interface UsbAudioDevice {
  availability: UsbAvailability;
  name: string | null;
  manufacturer: string | null;
  detail: string;
  hasPermission: boolean;
}

export interface BridgeStatus {
  isRunning: boolean;
  isForegroundService: boolean;
  inputId: number | null;
  outputId: number | null;
  sampleRate: number | null;
  errorMessage: string | null;
}

export interface AudioRoute {
  id: string;
  source: string;
  destination: string;
  description: string;
  enabled: boolean;
}

export const DEFAULT_BRIDGE_SETTINGS: BridgeSettings = {
  sampleRate: "48000",
  bitDepth: "16-bit PCM",
  channels: "Stereo",
  inputGain: 50,
  autoStart: false,
  monitorOutput: true,
  keepScreenAwake: true,
  selectedInputId: null,
  selectedOutputId: null,
};

export const DEFAULT_BRIDGE_STATUS: BridgeStatus = {
  isRunning: false,
  isForegroundService: false,
  inputId: null,
  outputId: null,
  sampleRate: null,
  errorMessage: null,
};

export const DEFAULT_AUDIO_ROUTE: AudioRoute = {
  id: "physical-usb-stereo",
  source: "Escolha uma entrada USB",
  destination: "Escolha uma saída física",
  description: "A ponte encaminha PCM estéreo somente entre os dispositivos físicos selecionados pelo Android.",
  enabled: false,
};

export const UNSUPPORTED_USB_DEVICE: UsbAudioDevice = {
  availability: "unavailable",
  name: null,
  manufacturer: null,
  detail: "Instale a build Android 0.0.2 para detectar as interfaces USB Audio Class reconhecidas pelo aparelho.",
  hasPermission: false,
};
