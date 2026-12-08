import type { Metadata, Viewport } from "next";
import BackendGate from "@/components/BackendGate";
import TabBar from "@/components/TabBar";
import "./globals.css";

export const metadata: Metadata = {
  title: "jaBEva",
  description: "키워드별 개념 학습과 퀴즈",
  manifest: "/manifest.webmanifest",
  icons: { icon: "/icon-192.png", apple: "/icon-192.png" },
};

export const viewport: Viewport = {
  themeColor: "#2563eb",
  width: "device-width",
  initialScale: 1,
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="ko">
      <body>
        <BackendGate>
          <main className="content">{children}</main>
          <TabBar />
        </BackendGate>
      </body>
    </html>
  );
}
