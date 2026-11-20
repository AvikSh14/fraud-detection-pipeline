"use server";

import { refresh } from "next/cache";
import { changeAlertStatus, isAlertStatus } from "@/lib/alerts";

export type ReviewActionState = { errorMessage: string | null };

const uuidPattern = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

export async function reviewAlert(
  _previousState: ReviewActionState,
  formData: FormData,
): Promise<ReviewActionState> {
  const alertId = formData.get("alertId");
  const targetStatus = formData.get("targetStatus");
  const expectedVersion = Number(formData.get("expectedVersion"));

  if (typeof alertId !== "string" || !uuidPattern.test(alertId)) {
    return { errorMessage: "Unknown alert." };
  }
  if (!isAlertStatus(targetStatus) || !Number.isInteger(expectedVersion) || expectedVersion < 0) {
    return { errorMessage: "Invalid review action." };
  }

  const result = await changeAlertStatus(alertId, targetStatus, expectedVersion);
  refresh();
  return { errorMessage: result.ok ? null : result.message };
}
