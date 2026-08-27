import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import { Pressable, ScrollView, Switch, Text, View } from "react-native";

import { Divider, SectionCard, SectionHeading, StatusPill } from "@/components/bridge-ui";
import { ScreenContainer } from "@/components/screen-container";
import { useBridge } from "@/lib/bridge/bridge-provider";

function GainControl({ value, onChange }: { value: number; onChange: (value: number) => void }) {
  const changeBy = (amount: number) => onChange(Math.max(0, Math.min(100, value + amount)));
  return (
    <View className="rounded-2xl bg-background p-4">
      <View className="flex-row items-center justify-between">
        <View>
          <Text className="text-sm font-bold text-foreground">Ganho de entrada</Text>
          <Text className="mt-1 text-xs text-muted">Preferência aplicada pela integração nativa.</Text>
        </View>
        <Text className="text-xl font-extrabold text-primary">{value}%</Text>
      </View>
      <View className="mt-4 flex-row items-center justify-between gap-3">
        <Pressable
          accessibilityRole="button"
          accessibilityLabel="Diminuir ganho em cinco por cento"
          onPress={() => changeBy(-5)}
          style={({ pressed }) => ({ opacity: pressed ? 0.65 : 1 })}
          className="h-10 w-12 items-center justify-center rounded-xl bg-surface"
        >
          <MaterialIcons name="remove" size={21} color="#F4F7FB" />
        </Pressable>
        <View className="h-2 flex-1 overflow-hidden rounded-full bg-surface">
          <View style={{ width: `${value}%` }} className="h-full rounded-full bg-primary" />
        </View>
        <Pressable
          accessibilityRole="button"
          accessibilityLabel="Aumentar ganho em cinco por cento"
          onPress={() => changeBy(5)}
          style={({ pressed }) => ({ opacity: pressed ? 0.65 : 1 })}
          className="h-10 w-12 items-center justify-center rounded-xl bg-surface"
        >
          <MaterialIcons name="add" size={21} color="#F4F7FB" />
        </Pressable>
      </View>
    </View>
  );
}

export default function RoutesScreen() {
  const { route, settings, updateSettings, lifecycle } = useBridge();
  const routing = lifecycle === "recording";

  return (
    <ScreenContainer className="bg-background">
      <ScrollView className="flex-1" contentContainerClassName="gap-4 px-5 pb-8 pt-4" showsVerticalScrollIndicator={false}>
        <View>
          <Text className="text-[11px] font-extrabold tracking-[1.5px] text-primary">CONFIGURAÇÃO LOCAL</Text>
          <Text className="mt-2 text-3xl font-extrabold tracking-tight text-foreground">Rotas</Text>
          <Text className="mt-1 text-sm leading-5 text-muted">Defina como o perfil USB deve se comportar quando a integração Android estiver ativa.</Text>
        </View>

        <SectionCard>
          <SectionHeading icon="alt-route" title="Perfil de roteamento" subtitle="Um perfil local, persistido somente neste dispositivo." />
          <View className="rounded-2xl bg-background p-4">
            <View className="flex-row items-center justify-between gap-3">
              <Text className="flex-1 text-sm font-bold text-foreground">{route.source}</Text>
              <MaterialIcons name="arrow-forward" size={20} color="#32C5FF" />
            </View>
            <Text className="mt-2 text-sm font-bold text-foreground">{route.destination}</Text>
            <Text className="mt-2 text-xs leading-4 text-muted">{route.description}</Text>
          </View>
          <View className="mt-3 flex-row items-center justify-between">
            <StatusPill label={routing ? "SESSÃO ATIVA" : "PRONTO PARA USO"} tone={routing ? "success" : "accent"} />
            <Text className="text-xs font-semibold text-muted">Perfil VD-F9</Text>
          </View>
        </SectionCard>

        <SectionCard>
          <SectionHeading icon="equalizer" title="Nível de sinal" subtitle="Ajuste o ganho que será repassado ao mecanismo Android." />
          <GainControl value={settings.inputGain} onChange={(inputGain) => updateSettings({ inputGain })} />
        </SectionCard>

        <SectionCard>
          <SectionHeading icon="volume-up" title="Monitor de saída" subtitle="Encaminha o sinal ao destino de monitoramento definido pela integração nativa." />
          <View className="flex-row items-center justify-between rounded-2xl bg-background px-4 py-3">
            <View className="mr-4 flex-1">
              <Text className="text-sm font-bold text-foreground">Ativar monitoramento</Text>
              <Text className="mt-1 text-xs leading-4 text-muted">A preferência é salva e usada quando o módulo Android estiver presente.</Text>
            </View>
            <Switch
              value={settings.monitorOutput}
              onValueChange={(monitorOutput) => updateSettings({ monitorOutput })}
              trackColor={{ false: "#253047", true: "#21617D" }}
              thumbColor={settings.monitorOutput ? "#32C5FF" : "#C6D1E4"}
            />
          </View>
          <Divider />
          <View className="flex-row gap-3 rounded-2xl border border-warning/30 bg-warning/10 p-3">
            <MaterialIcons name="info-outline" size={19} color="#FFD77A" />
            <Text className="flex-1 text-xs leading-4 text-foreground">O Android não oferece uma rota padrão para injetar áudio como microfone em outros apps. Use o monitoramento local para validar a entrada e integre o serviço nativo quando precisar de um destino especializado.</Text>
          </View>
        </SectionCard>
      </ScrollView>
    </ScreenContainer>
  );
}
