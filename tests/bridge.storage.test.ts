import { describe, expect, it } from "vitest";

import { DEFAULT_BRIDGE_SETTINGS } from "../lib/bridge/models";
import { normalizeBridgeSettings } from "../lib/bridge/storage";

describe("normalizeBridgeSettings", () => {
  it("mantém os valores compatíveis do perfil de áudio", () => {
    expect(normalizeBridgeSettings({
      sampleRate: "48000",
      bitDepth: "24-bit PCM",
      channels: "Mono",
      inputGain: 78.4,
      autoStart: true,
      monitorOutput: true,
      keepScreenAwake: false,
    })).toEqual({
      sampleRate: "48000",
      bitDepth: "24-bit PCM",
      channels: "Mono",
      inputGain: 78,
      autoStart: true,
      monitorOutput: true,
      keepScreenAwake: false,
    });
  });

  it("recupera padrões seguros para dados ausentes ou fora do intervalo", () => {
    expect(normalizeBridgeSettings({ inputGain: 140, sampleRate: "96000" as never })).toEqual({
      ...DEFAULT_BRIDGE_SETTINGS,
      inputGain: 100,
    });

    expect(normalizeBridgeSettings({ inputGain: -30, keepScreenAwake: undefined })).toEqual({
      ...DEFAULT_BRIDGE_SETTINGS,
      inputGain: 0,
    });
  });
});
