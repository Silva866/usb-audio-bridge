import { describe, expect, it } from "vitest";

describe("autenticação Expo", () => {
  it("aceita o EXPO_TOKEN na API de workflows", async () => {
    const token = process.env.EXPO_TOKEN;
    expect(token, "EXPO_TOKEN deve ser configurado como segredo antes de habilitar a automação.").toBeTruthy();

    const response = await fetch("https://api.expo.dev/v2/workflows/dispatch", {
      method: "POST",
      signal: AbortSignal.timeout(12_000),
      headers: {
        Authorization: `Bearer ${token}`,
        "Content-Type": "application/json",
      },
      // Corpo propositalmente incompleto: a API deve reconhecer a credencial
      // antes de rejeitar a requisição de workflow por validação de campos.
      body: JSON.stringify({}),
    });

    expect(response.status, "A API Expo rejeitou a autenticação. Gere um novo Personal Access Token e atualize o segredo EXPO_TOKEN.").not.toBe(401);
    expect(response.status).not.toBe(500);
  }, 15_000);
});
