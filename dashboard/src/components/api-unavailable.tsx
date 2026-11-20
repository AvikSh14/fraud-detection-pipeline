export function ApiUnavailable({ error }: { error: unknown }) {
  const reason = error instanceof Error ? error.message : String(error);
  return (
    <div className="rounded-lg border border-rose-500/40 bg-rose-500/10 p-5 text-sm text-rose-200">
      <p className="font-medium">Could not reach the API service.</p>
      <p className="mt-1 text-rose-300/80">{reason}</p>
      <p className="mt-3 text-rose-300/80">
        Start it with <code className="font-mono">./gradlew bootRun</code> in <code className="font-mono">backend/api_service</code>.
      </p>
    </div>
  );
}
