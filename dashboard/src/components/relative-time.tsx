"use client";

import { useEffect, useState } from "react";
import { formatDateTime, formatRelativeTime } from "@/lib/alert-display";

export function RelativeTime({ timestamp }: { timestamp: string }) {
  const [nowMillis, setNowMillis] = useState<number | null>(null);

  useEffect(() => {
    const intervalId = setInterval(() => setNowMillis(Date.now()), 1000);
    return () => clearInterval(intervalId);
  }, []);

  return (
    <time dateTime={timestamp} title={formatDateTime(timestamp)}>
      {nowMillis === null ? formatDateTime(timestamp) : formatRelativeTime(timestamp, nowMillis)}
    </time>
  );
}
