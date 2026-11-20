export const alertStatuses = ["NEW", "IN_REVIEW", "CONFIRMED_FRAUD", "FALSE_POSITIVE"] as const;

export type AlertStatus = (typeof alertStatuses)[number];

export type Alert = {
  id: string;
  transactionReference: string;
  riskScore: number;
  cardId: string;
  ruleId: string;
  eventTime: string;
  status: AlertStatus;
  createdAt: string;
  updatedAt: string;
  version: number;
};

export type StatusChange = {
  previousStatus: AlertStatus;
  newStatus: AlertStatus;
  changedBy: string;
  changedAt: string;
};

export type Page<T> = {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
};

export type StatusChangeResult = { ok: true } | { ok: false; message: string };

const apiBaseUrl = process.env.API_BASE_URL ?? "http://localhost:8080";

export function isAlertStatus(value: unknown): value is AlertStatus {
  return typeof value === "string" && (alertStatuses as readonly string[]).includes(value);
}

async function apiGet<T>(path: string): Promise<T | null> {
  const response = await fetch(`${apiBaseUrl}${path}`, { cache: "no-store" });
  if (response.status === 404) {
    return null;
  }
  if (!response.ok) {
    throw new Error(`GET ${path} failed with HTTP ${response.status}`);
  }
  return response.json();
}

export async function listAlerts(options: {
  status?: AlertStatus;
  page: number;
  size: number;
}): Promise<Page<Alert>> {
  const query = new URLSearchParams({ page: String(options.page), size: String(options.size) });
  if (options.status) {
    query.set("status", options.status);
  }
  const alertPage = await apiGet<Page<Alert>>(`/alerts?${query}`);
  if (!alertPage) {
    throw new Error("GET /alerts returned 404");
  }
  return alertPage;
}

export async function countAlertsByStatus(): Promise<Record<AlertStatus, number>> {
  const counts = await Promise.all(
    alertStatuses.map(async (status) => {
      const alertPage = await listAlerts({ status, page: 0, size: 1 });
      return [status, alertPage.totalElements] as const;
    }),
  );
  return Object.fromEntries(counts) as Record<AlertStatus, number>;
}

export function getAlert(alertId: string): Promise<Alert | null> {
  return apiGet<Alert>(`/alerts/${encodeURIComponent(alertId)}`);
}

export async function getStatusHistory(alertId: string): Promise<StatusChange[]> {
  return (await apiGet<StatusChange[]>(`/alerts/${encodeURIComponent(alertId)}/history`)) ?? [];
}

export async function changeAlertStatus(
  alertId: string,
  targetStatus: AlertStatus,
  expectedVersion: number,
): Promise<StatusChangeResult> {
  const response = await fetch(`${apiBaseUrl}/alerts/${encodeURIComponent(alertId)}/status`, {
    method: "PATCH",
    cache: "no-store",
    headers: { "Content-Type": "application/json", "If-Match": `"${expectedVersion}"` },
    body: JSON.stringify({ status: targetStatus }),
  });
  if (response.ok) {
    return { ok: true };
  }
  if (response.status === 412) {
    return { ok: false, message: "Someone else changed this alert in the meantime. The latest version is shown now." };
  }
  const problem = await response.json().catch(() => null);
  const detail = typeof problem?.detail === "string" ? problem.detail : `HTTP ${response.status}`;
  return { ok: false, message: `The status change was rejected: ${detail}` };
}
