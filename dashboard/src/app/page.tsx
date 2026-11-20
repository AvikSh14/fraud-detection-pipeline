import Link from "next/link";
import { connection } from "next/server";
import { AlertsTable } from "@/components/alerts-table";
import { ApiUnavailable } from "@/components/api-unavailable";
import { AutoRefresh } from "@/components/auto-refresh";
import { alertStatuses, countAlertsByStatus, isAlertStatus, listAlerts, type AlertStatus } from "@/lib/alerts";
import { statusLabels } from "@/lib/alert-display";

const pageSize = 15;

const statusTileAccents: Record<AlertStatus, string> = {
  NEW: "text-sky-300",
  IN_REVIEW: "text-amber-300",
  CONFIRMED_FRAUD: "text-rose-300",
  FALSE_POSITIVE: "text-zinc-300",
};

function alertsHref(status: AlertStatus | undefined, page: number): string {
  const query = new URLSearchParams();
  if (status) {
    query.set("status", status);
  }
  if (page > 0) {
    query.set("page", String(page));
  }
  const queryString = query.toString();
  return queryString ? `/?${queryString}` : "/";
}

export default async function AlertsPage({ searchParams }: PageProps<"/">) {
  await connection();
  const { status: statusParameter, page: pageParameter } = await searchParams;
  const selectedStatus = isAlertStatus(statusParameter) ? statusParameter : undefined;
  const requestedPage = Number(pageParameter);
  const currentPage = Number.isInteger(requestedPage) && requestedPage > 0 ? requestedPage : 0;

  let alertPage;
  let statusCounts;
  try {
    [alertPage, statusCounts] = await Promise.all([
      listAlerts({ status: selectedStatus, page: currentPage, size: pageSize }),
      countAlertsByStatus(),
    ]);
  } catch (error) {
    return <ApiUnavailable error={error} />;
  }
  const totalAlerts = alertStatuses.reduce((sum, status) => sum + statusCounts[status], 0);

  return (
    <div className="space-y-8">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">Fraud alerts</h1>
          <p className="mt-1 text-sm text-zinc-400">
            Alerts arrive from Kafka, are stored once per event ID, and move through review here.
          </p>
        </div>
        <AutoRefresh />
      </div>

      <section className="grid grid-cols-2 gap-3 md:grid-cols-5">
        <Link
          href={alertsHref(undefined, 0)}
          className={`rounded-lg border p-4 transition hover:border-zinc-600 ${selectedStatus ? "border-zinc-800" : "border-zinc-500 bg-zinc-900"}`}
        >
          <p className="text-xs uppercase tracking-wide text-zinc-500">All alerts</p>
          <p className="mt-2 text-3xl font-semibold tabular-nums">{totalAlerts}</p>
        </Link>
        {alertStatuses.map((status) => (
          <Link
            key={status}
            href={alertsHref(status, 0)}
            className={`rounded-lg border p-4 transition hover:border-zinc-600 ${selectedStatus === status ? "border-zinc-500 bg-zinc-900" : "border-zinc-800"}`}
          >
            <p className="text-xs uppercase tracking-wide text-zinc-500">{statusLabels[status]}</p>
            <p className={`mt-2 text-3xl font-semibold tabular-nums ${statusTileAccents[status]}`}>
              {statusCounts[status]}
            </p>
          </Link>
        ))}
      </section>

      <section className="rounded-lg border border-zinc-800">
        <div className="flex items-center justify-between border-b border-zinc-800 px-4 py-3 text-sm">
          <span className="text-zinc-300">
            {selectedStatus ? statusLabels[selectedStatus] : "All alerts"}, newest first
          </span>
          <span className="tabular-nums text-zinc-500">{alertPage.totalElements} total</span>
        </div>
        <AlertsTable alerts={alertPage.content} />
        {alertPage.totalPages > 1 && (
          <div className="flex items-center justify-between border-t border-zinc-800 px-4 py-3 text-sm text-zinc-400">
            <span className="tabular-nums">
              Page {currentPage + 1} of {alertPage.totalPages}
            </span>
            <div className="flex gap-2">
              {currentPage > 0 && (
                <Link href={alertsHref(selectedStatus, currentPage - 1)} className="rounded-md border border-zinc-700 px-3 py-1 hover:border-zinc-500">
                  Previous
                </Link>
              )}
              {currentPage + 1 < alertPage.totalPages && (
                <Link href={alertsHref(selectedStatus, currentPage + 1)} className="rounded-md border border-zinc-700 px-3 py-1 hover:border-zinc-500">
                  Next
                </Link>
              )}
            </div>
          </div>
        )}
      </section>
    </div>
  );
}
