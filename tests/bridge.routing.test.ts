import { describe, expect, it } from "vitest";

import { DEFAULT_BRIDGE_SETTINGS, type AudioEndpoint } from "../lib/bridge/models";
import { createAudioRoute, getPhysicalOutputs, getUsbInputs } from "../lib/bridge/routing";

const usbInput: AudioEndpoint = { id: 10, name: "Interface USB", direction: "input", transport: "usb", isUsbAudio: true, sampleRates: [48000], channelCounts: [2], encodings: ["2"] };
const speaker: AudioEndpoint = { id: 20, name: "Alto-falante", direction: "output", transport: "built-in", isUsbAudio: false, sampleRates: [48000], channelCounts: [2], encodings: ["2"] };

describe("seleção de rotas físicas", () => {
  it("filtra entradas USB e destinos físicos de saída", () => {
    expect(getUsbInputs([usbInput, speaker])).toEqual([usbInput]);
    expect(getPhysicalOutputs([usbInput, speaker])).toEqual([speaker]);
  });

  it("habilita somente uma rota estéreo física completa", () => {
    const route = createAudioRoute([usbInput, speaker], { ...DEFAULT_BRIDGE_SETTINGS, selectedInputId: 10, selectedOutputId: 20 });
    expect(route).toMatchObject({ enabled: true, source: "Interface USB", destination: "Alto-falante" });
  });
});
