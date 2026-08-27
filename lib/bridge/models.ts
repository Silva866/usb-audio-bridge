export type SampleRate = "44100" | "48000";
export type BitDepth = "16-bit PCM" | "24-bit PCM";
export type ChannelMode = "Stereo" | "Mono";
export type BridgeLifecycle = "idle" | "preparing" | "recording" | "stopping" | "error";
export type UsbAvailability = "checking" | "ready" | "unavailable" | "error";

export interface BridgeSettings {
  sampleRate: SampleRate;
  bitDepth: BitDepth;
  channels: ChannelMode;
  inputGain: number;
  autoStart: boolean;
  monitorOutput: boolean;
  keepScreenAwake: boolean;
}

export interface UsbAudioDevice {
  availability: UsbAvailability;
  name: string | null;
  manufacturer: string | null;
  detail: string;
  hasPermission: boolean;
}

export interface AudioRoute {
  id: string;
  source: string;
  destination: string;
  description: string;
  enabled: boolean;
}

export const DEFAULT_BRIDGE_SETTINGS: BridgeSettings = {
  sampleRate: "44100",
  bitDepth: "16-bit PCM",
  channels: "Stereo",
  inputGain: 50,
  autoStart: false,
  monitorOutput: false,
  keepScreenAwake: true,
};

export const DEFAULT_AUDIO_ROUTE: AudioRoute = {
  id: "vd-f9-local-monitor",
  source: "Entrada USB (quando suportada pelo Android)",
  destination: "Monitoramento local",
  description: "O Android define a entrada ativa; a injeção em outros aplicativos exige módulo nativo dedicado.",
  enabled: true,
};

export const UNSUPPORTED_USB_DEVICE: UsbAudioDevice = {
  availability: "unavailable",
  name: null,
  manufacturer: null,
  detail: "A detecção USB requer o módulo Android nativo. A versão de pré-visualização mantém os controles e preferências locais disponíveis.",
  hasPermission: false,
};
