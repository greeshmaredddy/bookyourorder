import type { Metadata } from "next";
import "./globals.css";
import { Providers } from "@/components/Providers";

export const metadata: Metadata = {
  title: "BookYourOrder — Dine Without the Wait",
  description: "Browse menus, place orders, and track them in real-time at your favourite restaurants, cafes & hotels.",
  manifest: "/manifest.json",
  themeColor: "#0d0221",
  viewport: "width=device-width, initial-scale=1, maximum-scale=1",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <head>
        <link rel="preconnect" href="https://fonts.googleapis.com" />
        <link rel="preconnect" href="https://fonts.gstatic.com" crossOrigin="anonymous" />
      </head>
      <body>
        <div className="app-shell">
          <Providers>{children}</Providers>
        </div>
      </body>
    </html>
  );
}
