import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import { Pressable, ScrollView, Switch, Text, View } from "react-native";

import { SectionCard, SectionHeading, StatusPill } from "@/components/bridge-ui";
import { ScreenContainer } from "@/components/screen-container";
import { useBridge } from "@/lib/bridge/bridge-provider";
import type { SampleRate } from "@/lib/bridge/models";

function ChoiceRow<T extends string>({
  label,
  value,
  options,
  onChange,
}: {
  label: string;
  value: T;
  options: readonly T[];
  onChange: (value: T) => void;
}) {
  return (
    <View>
      <Text className="mb-2 text-xs font-extrabold tracking-wide text-muted">{label.toUpperCase()}</Text>
      <View className="flex-row gap-2">
        {options.map((option) => {
          const selected = option === value;
          return (
            <Pressable
              key={option}
              accessibilityRole="button"
              accessibilityState={{ selected }}
              onPress={() => onChange(option)}
              style={({ pressed }) => ({ opacity: pressed ? 0.72 : 1 })}
              className={`flex-1 rounded-xl border px-3 py-3 ${selected ? "border-primary bg-primary/15" : "border-border bg-background"}`}
            >
              <Text className={`text-center text-xs font-bold ${selected ? "text-primary" : "text-foreground"}`}>{option === "44100" ? "44,1 kHz" : option === "48000" ? "48 kHz" : option}</Text>
            </Pressable>
          );
        })}
      </View>
    </View>
  );
}

function ToggleRow({
  icon,
  title,
  detail,
  value,
  onChange,
}: {
  icon: React.ComponentProps<typeof MaterialIcons>["name"];
  title: string;
  detail: string;
  value: boolean;
  onChange: (value: boolean) => void;
}) {
  return (
    <View className="flex-row items-center gap-3 rounded-2xl bg-background p-4">
      <View className="h-10 w-10 items-center justify-center rounded-2xl bg-surface">
        <MaterialIcons name={icon} size={20} color="#7CDCFF" />
      </View>
      <View className="flex-1 pr-2">
        <Text className="text-sm font-bold text-foreground">{title}</Text>
        <Text className="mt-1 text-xs leading-4 text-muted">{detail}</Text>
      </View>
      <Switch
        value={value}
        onValueChange={onChange}
        trackColor={{ false: "#253047", true: "#21617D" }}
        thumbColor={value ? "#32C5FF" : "#C6D1E4"}
      />
    </View>
  );
}

export default function SettingsScreen() {
  const { settings, updateSettings, usbDevice } = useBridge();
  return (
    <ScreenContainer className="bg-background">
      <ScrollView className="flex-1" contentContainerClassName="gap-4 px-5 pb-8 pt-4" showsVerticalScrollIndicator={false}>
        <View>
          <Text className="text-[11px] font-extrabold tracking-[1.5px] text-primary">PREFERÊNCIAS DO DISPOSITIVO</Text>
          <Text className="mt-2 text-3xl font-extrabold tracking-tight text-foreground">Ajustes</Text>
          <Text className="mt-1 text-sm leading-5 text-muted">As escolhas são armazenadas somente neste aparelho.</Text>
        </View>

        <SectionCard>
          <SectionHeading icon="settings-input-component" title="Formato da ponte" subtitle="A ponte 0.0.2 encaminha PCM 16-bit em estéreo; o Android negocia a taxa compatível entre os dispositivos físicos." />
          <View className="gap-5">
            <ChoiceRow<SampleRate> label="Taxa de amostragem" value={settings.sampleRate} options={["44100", "48000"]} onChange={(sampleRate) => updateSettings({ sampleRate })} />
            <View className="flex-row gap-2"><View className="flex-1 rounded-xl border border-primary bg-primary/15 px-3 py-3"><Text className="text-center text-xs font-bold text-primary">PCM 16-bit</Text></View><View className="flex-1 rounded-xl border border-primary bg-primary/15 px-3 py-3"><Text className="text-center text-xs font-bold text-primary">Estéreo</Text></View></View>
          </View>
        </SectionCard>

        <SectionCard>
          <SectionHeading icon="bolt" title="Comportamento da sessão" subtitle="Defina como o app deve agir durante o uso e ao detectar o equipamento." />
          <View className="gap-3">
            <ToggleRow
              icon="usb"
              title="Iniciar ao conectar"
              detail="Prepara a seleção da próxima sessão quando uma interface USB Audio Class for detectada. A confirmação da sessão continua sendo feita por você."
              value={settings.autoStart}
              onChange={(autoStart) => updateSettings({ autoStart })}
            />
            <ToggleRow
              icon="screen-lock-portrait"
              title="Manter tela ativa"
              detail="Evita bloqueio de tela enquanto a ponte física estiver em execução."
              value={settings.keepScreenAwake}
              onChange={(keepScreenAwake) => updateSettings({ keepScreenAwake })}
            />
          </View>
        </SectionCard>

        <SectionCard>
          <SectionHeading icon="privacy-tip" title="Privacidade e compatibilidade" subtitle="O aplicativo não envia áudio, nomes de dispositivos ou configurações para servidores." />
          <View className="gap-3">
            <View className="flex-row items-center justify-between rounded-2xl bg-background p-4">
              <View className="flex-1 pr-3">
                <Text className="text-sm font-bold text-foreground">Integração USB</Text>
                <Text className="mt-1 text-xs leading-4 text-muted">{usbDevice.availability === "ready" ? "Interface USB Audio Class detectada." : "A detecção é disponibilizada somente na build Android 0.0.2."}</Text>
              </View>
              <StatusPill label={usbDevice.availability === "ready" ? "ATIVA" : "PENDENTE"} tone={usbDevice.availability === "ready" ? "success" : "warning"} />
            </View>
            <View className="flex-row gap-3 rounded-2xl bg-background p-4">
              <MaterialIcons name="lock-outline" size={20} color="#42D392" />
              <Text className="flex-1 text-xs leading-4 text-muted">As preferências permanecem no armazenamento local. A permissão de microfone é solicitada apenas ao iniciar a ponte; uma notificação persistente informa a execução em segundo plano.</Text>
            </View>
          </View>
        </SectionCard>
      </ScrollView>
    </ScreenContainer>
  );
}
