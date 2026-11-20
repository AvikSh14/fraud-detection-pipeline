"use client";

import { useActionState } from "react";
import { reviewAlert, type ReviewActionState } from "@/app/actions";
import type { AlertStatus } from "@/lib/alerts";
import { reviewActions } from "@/lib/alert-display";

const initialState: ReviewActionState = { errorMessage: null };

export function ReviewActions({
  alertId,
  status,
  version,
}: {
  alertId: string;
  status: AlertStatus;
  version: number;
}) {
  const [state, formAction, isPending] = useActionState(reviewAlert, initialState);
  const actions = reviewActions[status];
  const errorMessage = state.errorMessage && (
    <p role="alert" className="rounded-md border border-rose-500/40 bg-rose-500/10 px-3 py-2 text-sm text-rose-200">
      {state.errorMessage}
    </p>
  );

  if (actions.length === 0) {
    return (
      <div className="space-y-3">
        <p className="text-sm text-zinc-400">Review finished. No further status changes are allowed.</p>
        {errorMessage}
      </div>
    );
  }

  return (
    <form action={formAction} className="space-y-3">
      <input type="hidden" name="alertId" value={alertId} />
      <input type="hidden" name="expectedVersion" value={version} />
      <div className="flex flex-wrap gap-2">
        {actions.map((action) => (
          <button
            key={action.targetStatus}
            type="submit"
            name="targetStatus"
            value={action.targetStatus}
            disabled={isPending}
            className={`rounded-md px-3 py-1.5 text-sm font-medium transition disabled:opacity-50 ${action.tone}`}
          >
            {action.label}
          </button>
        ))}
      </div>
      <p className="text-xs text-zinc-500">
        Sent with <code className="font-mono">If-Match: &quot;{version}&quot;</code>, so a change made by someone else in
        the meantime is rejected instead of overwritten.
      </p>
      {errorMessage}
    </form>
  );
}
