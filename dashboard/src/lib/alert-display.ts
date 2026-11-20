import type { AlertStatus } from "@/lib/alerts";

export const statusLabels: Record<AlertStatus, string> = {
  NEW: "New",
  IN_REVIEW: "In review",
  CONFIRMED_FRAUD: "Confirmed fraud",
  FALSE_POSITIVE: "False positive",
};

export const statusBadgeClasses: Record<AlertStatus, string> = {
  NEW: "bg-sky-500/15 text-sky-300 ring-sky-500/30",
  IN_REVIEW: "bg-amber-500/15 text-amber-300 ring-amber-500/30",
  CONFIRMED_FRAUD: "bg-rose-500/15 text-rose-300 ring-rose-500/30",
  FALSE_POSITIVE: "bg-zinc-500/15 text-zinc-300 ring-zinc-500/30",
};

export const reviewActions: Record<AlertStatus, { targetStatus: AlertStatus; label: string; tone: string }[]> = {
  NEW: [{ targetStatus: "IN_REVIEW", label: "Start review", tone: "bg-amber-500 text-zinc-950 hover:bg-amber-400" }],
  IN_REVIEW: [
    { targetStatus: "CONFIRMED_FRAUD", label: "Confirm fraud", tone: "bg-rose-500 text-white hover:bg-rose-400" },
    { targetStatus: "FALSE_POSITIVE", label: "Mark false positive", tone: "bg-zinc-200 text-zinc-950 hover:bg-white" },
  ],
  CONFIRMED_FRAUD: [],
  FALSE_POSITIVE: [],
};

export function riskLevel(riskScore: number): { label: string; barClass: string; textClass: string } {
  if (riskScore >= 0.85) {
    return { label: "Critical", barClass: "bg-rose-500", textClass: "text-rose-300" };
  }
  if (riskScore >= 0.7) {
    return { label: "High", barClass: "bg-orange-500", textClass: "text-orange-300" };
  }
  return { label: "Medium", barClass: "bg-amber-400", textClass: "text-amber-200" };
}

export function formatDateTime(isoTimestamp: string): string {
  return new Date(isoTimestamp).toLocaleString("en-GB", {
    day: "2-digit",
    month: "short",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
  });
}

export function formatRelativeTime(isoTimestamp: string, nowMillis: number): string {
  const elapsedSeconds = Math.max(0, Math.round((nowMillis - Date.parse(isoTimestamp)) / 1000));
  if (elapsedSeconds < 60) {
    return `${elapsedSeconds}s ago`;
  }
  const elapsedMinutes = Math.floor(elapsedSeconds / 60);
  if (elapsedMinutes < 60) {
    return `${elapsedMinutes}m ago`;
  }
  const elapsedHours = Math.floor(elapsedMinutes / 60);
  if (elapsedHours < 24) {
    return `${elapsedHours}h ago`;
  }
  return `${Math.floor(elapsedHours / 24)}d ago`;
}

export function formatIngestDelay(eventTime: string, receivedAt: string): string {
  const delayMillis = Date.parse(receivedAt) - Date.parse(eventTime);
  if (delayMillis < 1000) {
    return `${Math.max(0, delayMillis)} ms`;
  }
  if (delayMillis < 60_000) {
    return `${(delayMillis / 1000).toFixed(1)} s`;
  }
  return `${Math.round(delayMillis / 60_000)} min`;
}
