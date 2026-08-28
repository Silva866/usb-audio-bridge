import { describe, expect, it } from "vitest";

import { DEFAULT_BRIDGE_SETTINGS } from "../lib/bridge/models";
import { normalizeBridgeSettings } from "../lib/bridge/storage";

describe("normalizeBridgeSettings", () => {
  it("preserva formato e dispositivos físicos selecionados", () => {
    expect(normalizeBridgeSettings({ sampleRate: "44100", inputGain: 78.4, autoStart: true, selectedInputId: 15, selectedOutputId: 24 })).toEqual({
      ...DEFAULT_BRIDGE_SETTINGS,
      sampleRate: "44100",
      inputGain: 78,
      autoStart: true,
      selectedInputId: 15,
      selectedOutputId: 24,
    });
  });

  it("recupera padrões seguros para ganho e identificadores inválidos", () => {
    expect(normalizeBridgeSettings({ inputGain: 140, selectedInputId: -1, selectedOutputId: 3.5 })).toEqual({
      ...DEFAULT_BRIDGE_SETTINGS,
      inputGain: 100,
    });
  });
});
