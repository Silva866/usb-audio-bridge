import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import { FlatList, Pressable, ScrollView, Text, View } from "react-native";

import { Divider, SectionCard, SectionHeading, StatusPill } from "@/components/bridge-ui";
import { ScreenContainer } from "@/components/screen-container";
import { useBridge } from "@/lib/bridge/bridge-provider";
import { getPhysicalOutputs, getUsbInputs, supportsStereo } from "@/lib/bridge/routing";
import type { AudioEndpoint } from "@/lib/bridge/models";

function EndpointRow({ endpoint, selected, onPress }: { endpoint: AudioEndpoint; selected: boolean; onPress: () => void }) {
  const stereo = supportsStereo(endpoint);
  return (
    <Pressable accessibilityRole="radio" accessibilityState={{ selected }} accessibilityLabel={`Selecionar ${endpoint.name}`} onPress={onPress} style={({ pressed }) => ({ opacity: pressed ? 0.7 : 1 })} className={`mb-2 flex-row items-center gap-3 rounded-2xl border p-3 ${selected ? "border-primary bg-primary/10" : "border-border bg-background"}`}>
      <View className={`h-10 w-10 items-center justify-center rounded-2xl ${selected ? "bg-primary/20" : "bg-surface"}`}><MaterialIcons name={endpoint.transport === "usb" ? "usb" : endpoint.direction === "output" ? "volume-up" : "mic"} size={20} color={selected ? "#32C5FF" : "#C6D1E4"} /></View>
      <View className="flex-1"><Text className="text-sm font-bold text-foreground">{endpoint.name}</Text><Text className="mt-1 text-xs text-muted">{endpoint.transport === "usb" ? "USB Audio Class" : endpoint.transport} · {stereo ? "estéreo disponível" : "estéreo não informado"}</Text></View>
      <MaterialIcons name={selected ? "radio-button-checked" : "radio-button-unchecked"} size={21} color={selected ? "#32C5FF" : "#9AAAC0"} />
    </Pressable>
  );
}

function EndpointList({ endpoints, selectedId, onSelect, emptyText }: { endpoints: AudioEndpoint[]; selectedId: number | null; onSelect: (id: number) => void; emptyText: string }) {
  if (endpoints.length === 0) return <View className="rounded-2xl bg-background p-4"><Text className="text-xs leading-4 text-muted">{emptyText}</Text></View>;
  return <FlatList data={endpoints} keyExtractor={(item) => String(item.id)} scrollEnabled={false} renderItem={({ item }) => <EndpointRow endpoint={item} selected={item.id === selectedId} onPress={() => onSelect(item.id)} />} />;
}

function GainControl({ value, onChange }: { value: number; onChange: (value: number) => void }) {
  const changeBy = (amount: number) => onChange(Math.max(0, Math.min(100, value + amount)));
  return <View className="rounded-2xl bg-background p-4"><View className="flex-row items-center justify-between"><View><Text className="text-sm font-bold text-foreground">Ganho de entrada</Text><Text className="mt-1 text-xs text-muted">Ajuste aplicado no fluxo da ponte.</Text></View><Text className="text-xl font-extrabold text-primary">{value}%</Text></View><View className="mt-4 flex-row items-center justify-between gap-3"><Pressable accessibilityRole="button" accessibilityLabel="Diminuir ganho" onPress={() => changeBy(-5)} style={({ pressed }) => ({ opacity: pressed ? 0.65 : 1 })} className="h-10 w-12 items-center justify-center rounded-xl bg-surface"><MaterialIcons name="remove" size={21} color="#F4F7FB" /></Pressable><View className="h-2 flex-1 overflow-hidden rounded-full bg-surface"><View style={{ width: `${value}%` }} className="h-full rounded-full bg-primary" /></View><Pressable accessibilityRole="button" accessibilityLabel="Aumentar ganho" onPress={() => changeBy(5)} style={({ pressed }) => ({ opacity: pressed ? 0.65 : 1 })} className="h-10 w-12 items-center justify-center rounded-xl bg-surface"><MaterialIcons name="add" size={21} color="#F4F7FB" /></Pressable></View></View>;
}

export default function RoutesScreen() {
  const { endpoints, settings, route, lifecycle, isNativeAvailable, updateSettings, refreshDevices } = useBridge();
  const inputs = getUsbInputs(endpoints);
  const outputs = getPhysicalOutputs(endpoints);
  const running = lifecycle === "running";

  return (
    <ScreenContainer className="bg-background">
      <ScrollView className="flex-1" contentContainerClassName="gap-4 px-5 pb-8 pt-4" showsVerticalScrollIndicator={false}>
        <View className="flex-row items-start justify-between"><View className="flex-1 pr-3"><Text className="text-[11px] font-extrabold tracking-[1.5px] text-primary">DISPOSITIVOS FÍSICOS</Text><Text className="mt-2 text-3xl font-extrabold tracking-tight text-foreground">Rotas</Text><Text className="mt-1 text-sm leading-5 text-muted">Escolha uma entrada USB e uma saída física compatíveis com estéreo.</Text></View><Pressable accessibilityRole="button" accessibilityLabel="Atualizar dispositivos" onPress={() => void refreshDevices()} style={({ pressed }) => ({ opacity: pressed ? 0.65 : 1 })} className="rounded-xl bg-surface p-3"><MaterialIcons name="refresh" size={20} color="#32C5FF" /></Pressable></View>

        <SectionCard>
          <SectionHeading icon="usb" title="Entrada USB" subtitle="Interfaces USB Audio Class que o Android reconhece como fonte de áudio." />
          <EndpointList endpoints={inputs} selectedId={settings.selectedInputId} onSelect={(selectedInputId) => updateSettings({ selectedInputId })} emptyText={isNativeAvailable ? "Conecte uma interface USB de áudio e toque em atualizar." : "Instale a build Android 0.0.2 para listar interfaces USB físicas."} />
        </SectionCard>

        <SectionCard>
          <SectionHeading icon="volume-up" title="Destino físico" subtitle="Saídas físicas disponíveis no aparelho: USB, fones, Bluetooth ou alto-falante." />
          <EndpointList endpoints={outputs} selectedId={settings.selectedOutputId} onSelect={(selectedOutputId) => updateSettings({ selectedOutputId })} emptyText={isNativeAvailable ? "Nenhuma saída física foi informada pelo Android." : "Os destinos físicos serão exibidos na build Android."} />
        </SectionCard>

        <SectionCard>
          <SectionHeading icon="alt-route" title="Rota selecionada" subtitle="Somente uma rota estéreo física pode ser ativa por vez." />
          <View className="rounded-2xl bg-background p-4"><Text className="text-sm font-bold text-foreground">{route.source}</Text><View className="my-2 flex-row items-center gap-2"><View className="h-px flex-1 bg-primary" /><MaterialIcons name="arrow-downward" size={18} color="#32C5FF" /><View className="h-px flex-1 bg-primary" /></View><Text className="text-sm font-bold text-foreground">{route.destination}</Text><Text className="mt-3 text-xs leading-4 text-muted">{route.description}</Text></View>
          <View className="mt-3 flex-row items-center justify-between"><StatusPill label={running ? "PONTE ATIVA" : route.enabled ? "PRONTA" : "INCOMPLETA"} tone={running ? "success" : route.enabled ? "accent" : "warning"} /><Text className="text-xs font-semibold text-muted">{Number(settings.sampleRate) / 1000} kHz · estéreo</Text></View>
        </SectionCard>

        <SectionCard><SectionHeading icon="equalizer" title="Nível de sinal" subtitle="O ajuste é preparado para ser aplicado durante a cópia PCM da ponte." /><GainControl value={settings.inputGain} onChange={(inputGain) => updateSettings({ inputGain })} /><Divider /><View className="flex-row gap-3 rounded-2xl border border-warning/30 bg-warning/10 p-3"><MaterialIcons name="info-outline" size={19} color="#FFD77A" /><Text className="flex-1 text-xs leading-4 text-foreground">Aplicativos externos não podem ser escolhidos como destino: o Android não permite que um APK comum injete um microfone virtual neles. Selecione uma saída física para a ponte.</Text></View></SectionCard>
      </ScrollView>
    </ScreenContainer>
  );
}
