import type { Metadata } from "next";
import { ExamLabPage } from "@/components/exam/ExamLabPage";

export const metadata: Metadata = { title: "Mock Exam Lab — Scheduler" };

export default async function ExamSchedulerPage({ searchParams }: { searchParams: Promise<{ task?: string }> }) {
  const { task } = await searchParams;
  return <ExamLabPage projectId="scheduler" task={task} />;
}
