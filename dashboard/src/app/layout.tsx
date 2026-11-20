import type { Metadata } from "next";
import { Geist, Geist_Mono } from "next/font/google";
import Link from "next/link";
import "./globals.css";

const geistSans = Geist({
  variable: "--font-geist-sans",
  subsets: ["latin"],
});

const geistMono = Geist_Mono({
  variable: "--font-geist-mono",
  subsets: ["latin"],
});

export const metadata: Metadata = {
  title: "Fraud alerts",
  description: "Analyst console for the real time fraud detection pipeline",
};

const grafanaUrl = process.env.GRAFANA_URL ?? "http://localhost:3001";

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="en" className={`${geistSans.variable} ${geistMono.variable} h-full antialiased`}>
      <body className="flex min-h-full flex-col font-sans">
        <header className="border-b border-zinc-800 bg-zinc-950/80">
          <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3 sm:px-6">
            <Link href="/" className="flex items-center gap-2 font-semibold tracking-tight">
              <span className="grid h-7 w-7 place-items-center rounded-md bg-rose-500 text-sm text-white">F</span>
              Fraud pipeline
              <span className="hidden text-sm font-normal text-zinc-500 sm:inline">analyst console</span>
            </Link>
            <nav className="flex items-center gap-5 text-sm text-zinc-400">
              <Link href="/" className="hover:text-zinc-100">
                Alerts
              </Link>
              <a href={grafanaUrl} target="_blank" rel="noreferrer" className="hover:text-zinc-100">
                Metrics (Grafana) ↗
              </a>
            </nav>
          </div>
        </header>
        <main className="mx-auto w-full max-w-6xl flex-1 px-4 py-8 sm:px-6">{children}</main>
      </body>
    </html>
  );
}
