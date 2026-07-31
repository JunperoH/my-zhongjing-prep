import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "稳稳上岸｜2026中级经济师学习计划",
  description:
    "8月1日起的106天中级经济师学习计划，含经济基础与建筑房地产49章考点、打卡和错题记录。",
  openGraph: {
    title: "稳稳上岸｜2026中级经济师学习计划",
    description: "Day 1从8月1日开始：106天路线、49章考点、每日任务与错题回炉。",
    images: ["/og.png"],
  },
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="zh-CN">
      <body>{children}</body>
    </html>
  );
}
