import Link from "next/link";
import { RiskScore, RuleBadge, StatusBadge } from "@/components/alert-badges";
import type { Alert } from "@/lib/alerts";
import { RelativeTime } from "@/components/relative-time";
import { formatIngestDelay } from "@/lib/alert-display";

export function AlertsTable({ alerts }: { alerts: Alert[] }) {
  if (alerts.length === 0) {
    return (
      <p className="px-4 py-12 text-center text-sm text-zinc-500">
        No alerts yet. Publish some with <code className="font-mono">infrastructure/scripts/publish-demo-alerts.sh</code>.
      </p>
    );
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[720px] text-left text-sm">
        <thead className="text-xs uppercase tracking-wide text-zinc-500">
          <tr className="border-b border-zinc-800">
            <th className="px-4 py-2 font-medium">Risk</th>
            <th className="px-4 py-2 font-medium">Rule</th>
            <th className="px-4 py-2 font-medium">Card</th>
            <th className="px-4 py-2 font-medium">Status</th>
            <th className="px-4 py-2 font-medium">Raised</th>
            <th className="px-4 py-2 text-right font-medium">Ingest delay</th>
          </tr>
        </thead>
        <tbody>
          {alerts.map((alert) => (
            <tr key={alert.id} className="group border-b border-zinc-900 last:border-0 hover:bg-zinc-900/60">
              <td className="px-4 py-2.5">
                <Link href={`/alerts/${alert.id}`} className="block">
                  <RiskScore riskScore={alert.riskScore} />
                </Link>
              </td>
              <td className="px-4 py-2.5">
                <Link href={`/alerts/${alert.id}`} className="block">
                  <RuleBadge ruleId={alert.ruleId} />
                </Link>
              </td>
              <td className="px-4 py-2.5 font-mono text-xs text-zinc-300">{alert.cardId}</td>
              <td className="px-4 py-2.5">
                <StatusBadge status={alert.status} />
              </td>
              <td className="px-4 py-2.5 text-zinc-400">
                <RelativeTime timestamp={alert.eventTime} />
              </td>
              <td className="px-4 py-2.5 text-right tabular-nums text-zinc-500">
                {formatIngestDelay(alert.eventTime, alert.createdAt)}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
