import type { Metadata, Viewport } from "next";
import localFont from "next/font/local";
import { site } from "./content";
import "./tokens.css";
import "./globals.css";
import "./demo-themes.css";
import "./demos.css";

const allo = localFont({ src: "./fonts/allo.woff2", weight: "300 800", display: "swap", variable: "--font-sans" });

const base = process.env.BASE_PATH;

export const metadata: Metadata = {
  metadataBase: new URL(`${(process.env.SITE_URL || `https://${site.repo.split("/")[0]}.github.io${base}`).replace(/\/$/, "")}/`),
  alternates: { canonical: "./" },
  title: site.title,
  description: site.description,
  icons: { icon: `${base}/logo.svg`, apple: `${base}/apple-touch-icon.png` },
  openGraph: {
    title: site.title,
    description: site.description,
    type: "website",
    url: "./",
    siteName: site.name,
    images: [{ url: "og.png", width: 1200, height: 630, alt: `kit: ${site.headline.before}${site.headline.mark}${site.headline.after}` }],
  },
  twitter: { card: "summary_large_image" },
};

export const viewport: Viewport = {
  themeColor: [
    { media: "(prefers-color-scheme: light)", color: site.themeColor.light },
    { media: "(prefers-color-scheme: dark)", color: site.themeColor.dark },
  ],
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en" className={allo.variable}>
      <body>{children}</body>
    </html>
  );
}
