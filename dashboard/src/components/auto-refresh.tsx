"use client";

import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";

const refreshIntervalMillis = 5000;

export function AutoRefresh() {
  const router = useRouter();
  const [isLive, setIsLive] = useState(true);

  useEffect(() => {
    if (!isLive) {
      return;
    }
    const intervalId = setInterval(() => router.refresh(), refreshIntervalMillis);
    return () => clearInterval(intervalId);
  }, [isLive, router]);

  return (
    <button
      type="button"
      onClick={() => setIsLive((wasLive) => !wasLive)}
      className="inline-flex items-center gap-2 rounded-full border border-zinc-700 px-3 py-1 text-xs text-zinc-300 hover:border-zinc-500"
      aria-pressed={isLive}
    >
      <span className={`h-2 w-2 rounded-full ${isLive ? "animate-pulse bg-emerald-400" : "bg-zinc-600"}`} />
      {isLive ? "Live, refreshing every 5 s" : "Paused"}
    </button>
  );
}
