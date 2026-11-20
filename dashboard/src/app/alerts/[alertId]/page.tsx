import Link from "next/link";
import { notFound } from "next/navigation";
import { connection } from "next/server";
import { RiskScore, RuleBadge, StatusBadge } from "@/components/alert-badges";
import { ApiUnavailable } from "@/components/api-unavailable";
import { ReviewActions } from "@/components/review-actions";
import { getAlert, getStatusHistory } from "@/lib/alerts";
import { formatDateTime, formatIngestDelay, riskLevel, statusLabels } from "@/lib/alert-display";

const uuidPattern = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

export default async function AlertDetailPage({ params }: PageProps<"/alerts/[alertId]">) {
  await connection();
  const { alertId } = await params;
  if (!uuidPattern.test(alertId)) {
    notFound();
  }

  let alert;
  let statusHistory;
  try {
    [alert, statusHistory] = await Promise.all([getAlert(alertId), getStatusHistory(alertId)]);
  } catch (error) {
    return <ApiUnavailable error={error} />;
  }
  if (!alert) {
    notFound();
  }

  const details: { label: string; value: React.ReactNode }[] = [
    { label: "Alert ID (event ID)", value: <span className="font-mono text-xs">{alert.id}</span> },
    { label: "Transaction", value: <span className="font-mono text-xs">{alert.transactionReference}</span> },
    { label: "Card", value: <span className="font-mono text-xs">{alert.cardId}</span> },
    { label: "Rule", value: <RuleBadge ruleId={alert.ruleId} /> },
    { label: "Raised by the detector", value: formatDateTime(alert.eventTime) },
    { label: "Stored by the API", value: `${formatDateTime(alert.createdAt)} (${formatIngestDelay(alert.eventTime, alert.createdAt)} later)` },
    { label: "Last updated", value: formatDateTime(alert.updatedAt) },
    { label: "Version", value: <span className="tabular-nums">{alert.version}</span> },
  ];

  return (
    <div className="space-y-6">
      <Link href="/" className="text-sm text-zinc-400 hover:text-zinc-100">
        ← All alerts
      </Link>

      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <div className="flex items-center gap-3">
            <h1 className="text-2xl font-semibold tracking-tight">{riskLevel(alert.riskScore).label} risk alert</h1>
            <StatusBadge status={alert.status} />
          </div>
          <div className="mt-2">
            <RiskScore riskScore={alert.riskScore} />
          </div>
        </div>
      </div>

      <div className="grid gap-6 lg:grid-cols-3">
        <section className="rounded-lg border border-zinc-800 lg:col-span-2">
          <h2 className="border-b border-zinc-800 px-4 py-3 text-sm font-medium text-zinc-300">Details</h2>
          <dl className="divide-y divide-zinc-900">
            {details.map((detail) => (
              <div key={detail.label} className="grid grid-cols-3 gap-4 px-4 py-2.5 text-sm">
                <dt className="text-zinc-500">{detail.label}</dt>
                <dd className="col-span-2 text-zinc-200">{detail.value}</dd>
              </div>
            ))}
          </dl>
        </section>

        <div className="space-y-6">
          <section className="rounded-lg border border-zinc-800 p-4">
            <h2 className="mb-3 text-sm font-medium text-zinc-300">Review</h2>
            <ReviewActions alertId={alert.id} status={alert.status} version={alert.version} />
          </section>

          <section className="rounded-lg border border-zinc-800 p-4">
            <h2 className="mb-3 text-sm font-medium text-zinc-300">Audit trail</h2>
            {statusHistory.length === 0 ? (
              <p className="text-sm text-zinc-500">No status changes yet.</p>
            ) : (
              <ol className="space-y-3 border-l border-zinc-800 pl-4">
                {statusHistory.map((statusChange) => (
                  <li key={statusChange.changedAt} className="relative text-sm">
                    <span className="absolute -left-[21px] top-1.5 h-2 w-2 rounded-full bg-zinc-500" />
                    <p className="text-zinc-200">
                      {statusLabels[statusChange.previousStatus]} → {statusLabels[statusChange.newStatus]}
                    </p>
                    <p className="text-xs text-zinc-500">
                      {formatDateTime(statusChange.changedAt)} by {statusChange.changedBy}
                    </p>
                  </li>
                ))}
              </ol>
            )}
          </section>
        </div>
      </div>
    </div>
  );
}
