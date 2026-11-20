import type { AlertStatus } from "@/lib/alerts";
import { riskLevel, statusBadgeClasses, statusLabels } from "@/lib/alert-display";

export function StatusBadge({ status }: { status: AlertStatus }) {
  return (
    <span className={`inline-flex rounded-md px-2 py-0.5 text-xs font-medium ring-1 ring-inset ${statusBadgeClasses[status]}`}>
      {statusLabels[status]}
    </span>
  );
}

export function RiskScore({ riskScore }: { riskScore: number }) {
  const level = riskLevel(riskScore);
  return (
    <div className="flex items-center gap-2" title={`${level.label} risk`}>
      <div className="h-1.5 w-16 overflow-hidden rounded-full bg-zinc-800">
        <div className={`h-full ${level.barClass}`} style={{ width: `${Math.round(riskScore * 100)}%` }} />
      </div>
      <span className={`tabular-nums text-xs font-medium ${level.textClass}`}>{riskScore.toFixed(2)}</span>
    </div>
  );
}

export function RuleBadge({ ruleId }: { ruleId: string }) {
  return (
    <span className="rounded bg-zinc-800 px-1.5 py-0.5 font-mono text-[11px] text-zinc-300">{ruleId}</span>
  );
}
