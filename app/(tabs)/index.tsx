import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import { useRouter } from "expo-router";
import { useEffect } from "react";
import { ActivityIndicator, Pressable, ScrollView, Switch, Text, View } from "react-native";

import { Divider, SectionCard, SectionHeading, StatusPill } from "@/components/bridge-ui";
import { ScreenContainer } from "@/components/screen-container";
import { useBridge } from "@/lib/bridge/bridge-provider";

function ActionButton({
  label,
  onPress,
  kind = "primary",
  disabled = false,
  icon,
}: {
  label: string;
  onPress: () => void;
  kind?: "primary" | "secondary" | "danger";
  disabled?: boolean;
  icon: React.ComponentProps<typeof MaterialIcons>["name"];
}) {
  const colors = {
    primary: { background: "#32C5FF", text: "#06131C" },
    secondary: { background: "#253047", text: "#F4F7FB" },
    danger: { background: "#5A2934", text: "#FFD8DD" },
  }[kind];

  return (
    <Pressable
      accessibilityRole="button"
      accessibilityLabel={label}
      disabled={disabled}
      onPress={onPress}
      style={({ pressed }) => ({
        backgroundColor: colors.background,
        opacity: disabled ? 0.5 : pressed ? 0.82 : 1,
        transform: [{ scale: pressed && !disabled ? 0.98 : 1 }],
      })}
      className="h-12 flex-row items-center justify-center gap-2 rounded-2xl"
    >
      <MaterialIcons name={icon} size={20} color={colors.text} />
      <Text style={{ color: colors.text }} className="text-sm font-extrabold">{label}</Text>
    </Pressable>
  );
}

function deviceTone(availability: string) {
  if (availability === "ready") return "success" as const;
  if (availability === "error") return "error" as const;
  if (availability === "checking") return "accent" as const;
  return "warning" as const;
}

export default function BridgeScreen() {
  const router = useRouter();
  const {
    settings,
    usbDevice,
    lifecycle,
    isReady,
    errorMessage,
    updateSettings,
    inspectDevice,
    startMonitoring,
    stopMonitoring,
    clearError,
  } = useBridge();

  useEffect(() => {
    void inspectDevice();
  }, [inspectDevice]);

  const monitoring = lifecycle === "recording";
  const busy = lifecycle === "preparing" || lifecycle === "stopping";
  const lifecycleLabel = monitoring ? "MONITORANDO" : lifecycle === "preparing" ? "PREPARANDO" : "EM ESPERA";

  return (
    <ScreenContainer className="bg-background">
      <ScrollView className="flex-1" contentContainerClassName="gap-4 px-5 pb-8 pt-4" showsVerticalScrollIndicator={false}>
        <View className="mb-1 flex-row items-start justify-between">
          <View className="flex-1 pr-3">
            <View className="mb-2 flex-row items-center gap-2">
              <View className="h-2 w-2 rounded-full bg-primary" />
              <Text className="text-[11px] font-extrabold tracking-[1.5px] text-primary">CONTROLE DE ÁUDIO USB</Text>
            </View>
            <Text className="text-3xl font-extrabold tracking-tight text-foreground">USB Audio Bridge</Text>
            <Text className="mt-1 text-sm leading-5 text-muted">Monitoramento e configuração local para interfaces USB no Android.</Text>
          </View>
          <StatusPill label={lifecycleLabel} tone={monitoring ? "success" : "neutral"} />
        </View>

        <SectionCard>
          <SectionHeading icon="usb" title="Interface USB" subtitle="Verifique a conexão e a permissão do dispositivo de áudio." />
          <View className="flex-row items-center gap-3 rounded-2xl bg-background p-4">
            <View className="h-11 w-11 items-center justify-center rounded-2xl bg-primary/10">
              {usbDevice.availability === "checking" ? (
                <ActivityIndicator color="#32C5FF" />
              ) : (
                <MaterialIcons name={usbDevice.availability === "ready" ? "headphones" : "usb-off"} size={22} color={usbDevice.availability === "ready" ? "#42D392" : "#F5B942"} />
              )}
            </View>
            <View className="flex-1">
              <Text className="text-sm font-bold leading-5 text-foreground">{usbDevice.name ?? "Módulo USB nativo indisponível"}</Text>
              <Text className="mt-1 text-xs leading-4 text-muted">{usbDevice.detail}</Text>
            </View>
          </View>
          <View className="mt-3 flex-row items-center justify-between gap-3">
            <StatusPill label={usbDevice.availability === "ready" ? "DISPOSITIVO PRONTO" : "VERIFICAÇÃO NECESSÁRIA"} tone={deviceTone(usbDevice.availability)} />
            <Pressable
              accessibilityRole="button"
              accessibilityLabel="Verificar interface USB"
              onPress={() => void inspectDevice()}
              style={({ pressed }) => ({ opacity: pressed ? 0.62 : 1 })}
              className="flex-row items-center gap-1.5 py-2"
            >
              <MaterialIcons name="refresh" size={18} color="#7CDCFF" />
              <Text className="text-xs font-bold text-primary">Verificar</Text>
            </Pressable>
          </View>
        </SectionCard>

        <SectionCard>
          <SectionHeading icon="graphic-eq" title="Fluxo de sinal" subtitle="A captura local utiliza a entrada que o Android disponibilizar ao aplicativo." />
          <View className="flex-row items-center">
            <View className="flex-1 rounded-2xl bg-background p-3">
              <Text className="text-[10px] font-extrabold tracking-wide text-muted">ORIGEM</Text>
              <Text className="mt-1 text-sm font-bold text-foreground">Entrada do sistema</Text>
            </View>
            <MaterialIcons name="arrow-forward" size={22} color="#32C5FF" />
            <View className="flex-1 rounded-2xl bg-background p-3">
              <Text className="text-[10px] font-extrabold tracking-wide text-muted">DESTINO</Text>
              <Text className="mt-1 text-sm font-bold text-foreground">Arquivo local</Text>
            </View>
          </View>
          <Divider />
          <View className="flex-row gap-2">
            <StatusPill label={`${Number(settings.sampleRate) / 1000} kHz`} tone="accent" />
            <StatusPill label={settings.bitDepth} tone="neutral" />
            <StatusPill label={settings.channels} tone="neutral" />
          </View>
          <Text className="mt-3 text-xs leading-4 text-muted">Os medidores L/R e o encaminhamento para outros apps ficam disponíveis quando a build incluir o módulo Android USB nativo.</Text>
        </SectionCard>

        <SectionCard>
          <SectionHeading icon="mic" title="Monitoramento local" subtitle="Grave a entrada padrão do Android para validar a sessão de áudio." />
          {errorMessage ? (
            <Pressable onPress={clearError} style={({ pressed }) => ({ opacity: pressed ? 0.75 : 1 })} className="mb-4 rounded-2xl border border-error/50 bg-error/10 p-3">
              <View className="flex-row gap-2">
                <MaterialIcons name="error-outline" size={18} color="#FFB7C2" />
                <Text className="flex-1 text-xs leading-4 text-foreground">{errorMessage} Toque para fechar.</Text>
              </View>
            </Pressable>
          ) : null}
          {monitoring ? (
            <ActionButton label="Parar monitoramento" icon="stop-circle" kind="danger" onPress={() => void stopMonitoring()} />
          ) : (
            <ActionButton label={busy ? "Preparando…" : "Iniciar monitoramento"} icon="play-circle" disabled={!isReady || busy} onPress={() => void startMonitoring()} />
          )}
          <View className="mt-4 flex-row items-center justify-between rounded-2xl bg-background px-4 py-3">
            <View className="mr-4 flex-1">
              <Text className="text-sm font-bold text-foreground">Manter tela ativa</Text>
              <Text className="mt-0.5 text-xs leading-4 text-muted">Evita o bloqueio durante o monitoramento.</Text>
            </View>
            <Switch
              value={settings.keepScreenAwake}
              onValueChange={(keepScreenAwake) => updateSettings({ keepScreenAwake })}
              trackColor={{ false: "#253047", true: "#21617D" }}
              thumbColor={settings.keepScreenAwake ? "#32C5FF" : "#C6D1E4"}
            />
          </View>
        </SectionCard>

        <Pressable
          accessibilityRole="button"
          accessibilityLabel="Abrir ajustes de áudio"
          onPress={() => router.push("/(tabs)/settings")}
          style={({ pressed }) => ({ opacity: pressed ? 0.7 : 1 })}
          className="flex-row items-center justify-between rounded-2xl border border-border bg-surface px-5 py-4"
        >
          <View className="flex-row items-center gap-3">
            <MaterialIcons name="tune" size={20} color="#32C5FF" />
            <Text className="text-sm font-bold text-foreground">Ajustar formato, ganho e comportamento</Text>
          </View>
          <MaterialIcons name="chevron-right" size={22} color="#C6D1E4" />
        </Pressable>
      </ScrollView>
    </ScreenContainer>
  );
}
