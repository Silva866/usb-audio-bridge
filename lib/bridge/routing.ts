import type { AudioEndpoint, AudioRoute, BridgeSettings } from "./models";

export function isInput(endpoint: AudioEndpoint): boolean {
  return endpoint.direction === "input" || endpoint.direction === "duplex";
}

export function isOutput(endpoint: AudioEndpoint): boolean {
  return endpoint.direction === "output" || endpoint.direction === "duplex";
}

export function supportsStereo(endpoint: AudioEndpoint): boolean {
  return endpoint.channelCounts.length === 0 || endpoint.channelCounts.includes(2);
}

export function getUsbInputs(endpoints: AudioEndpoint[]): AudioEndpoint[] {
  return endpoints.filter((endpoint) => endpoint.isUsbAudio && isInput(endpoint));
}

export function getPhysicalOutputs(endpoints: AudioEndpoint[]): AudioEndpoint[] {
  return endpoints.filter(isOutput);
}

export function selectAvailableEndpoint(
  endpoints: AudioEndpoint[],
  selectedId: number | null,
): AudioEndpoint | null {
  return endpoints.find((endpoint) => endpoint.id === selectedId) ?? endpoints[0] ?? null;
}

export function createAudioRoute(
  endpoints: AudioEndpoint[],
  settings: BridgeSettings,
): AudioRoute {
  const source = selectAvailableEndpoint(getUsbInputs(endpoints), settings.selectedInputId);
  const destination = selectAvailableEndpoint(getPhysicalOutputs(endpoints), settings.selectedOutputId);
  const stereoReady = Boolean(source && destination && supportsStereo(source) && supportsStereo(destination));

  return {
    id: source && destination ? `${source.id}-${destination.id}` : "physical-usb-stereo",
    source: source?.name ?? "Nenhuma entrada USB detectada",
    destination: destination?.name ?? "Escolha uma saída física",
    description: stereoReady
      ? "PCM estéreo será encaminhado entre os dispositivos físicos selecionados enquanto a notificação da ponte estiver ativa."
      : "Selecione uma interface USB de entrada e uma saída física compatíveis com estéreo.",
    enabled: stereoReady,
  };
}
