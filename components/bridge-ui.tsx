import MaterialIcons from "@expo/vector-icons/MaterialIcons";
import { type ReactNode } from "react";
import { Text, View } from "react-native";

type Tone = "accent" | "success" | "warning" | "neutral" | "error";

const tones: Record<Tone, { background: string; foreground: string }> = {
  accent: { background: "#163A52", foreground: "#7CDCFF" },
  success: { background: "#173B35", foreground: "#7AE7BB" },
  warning: { background: "#4A3718", foreground: "#FFD77A" },
  neutral: { background: "#253047", foreground: "#C6D1E4" },
  error: { background: "#4B2630", foreground: "#FFB7C2" },
};

export function SectionCard({ children, className = "" }: { children: ReactNode; className?: string }) {
  return <View className={`rounded-[24px] border border-border bg-surface p-5 ${className}`}>{children}</View>;
}

export function SectionHeading({
  icon,
  title,
  subtitle,
}: {
  icon: React.ComponentProps<typeof MaterialIcons>["name"];
  title: string;
  subtitle?: string;
}) {
  return (
    <View className="mb-4 flex-row items-start gap-3">
      <View className="h-10 w-10 items-center justify-center rounded-2xl bg-primary/15">
        <MaterialIcons name={icon} size={21} color="#32C5FF" />
      </View>
      <View className="flex-1">
        <Text className="text-base font-bold leading-5 text-foreground">{title}</Text>
        {subtitle ? <Text className="mt-1 text-xs leading-4 text-muted">{subtitle}</Text> : null}
      </View>
    </View>
  );
}

export function StatusPill({ label, tone = "neutral" }: { label: string; tone?: Tone }) {
  const palette = tones[tone];
  return (
    <View style={{ backgroundColor: palette.background }} className="self-start rounded-full px-3 py-1">
      <Text style={{ color: palette.foreground }} className="text-[11px] font-bold tracking-wide">{label}</Text>
    </View>
  );
}

export function Divider() {
  return <View className="my-4 h-px bg-border" />;
}
