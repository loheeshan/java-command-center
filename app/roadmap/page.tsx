import type { Metadata } from "next";
import { Roadmap } from "@/components/dashboard/Roadmap";
import { Journey } from "@/components/dashboard/Journey";
import { PageHeader } from "@/components/ui/primitives";

export const metadata: Metadata = { title: "Study Roadmap" };

export default function RoadmapPage() {
  return (
    <>
      <PageHeader eyebrow="Thu 3 → Fri 4 December · Asia/Colombo" title="Study Roadmap">
        Compressed plan for the rescheduled practical: Thursday 18:00 to Session 1 on Friday 4 December, 13:30. It is a starting point, not an obligation — track what you actually completed and the app adjusts.
      </PageHeader>
      <div className="mb-6"><Journey /></div>
      <h2 className="mb-3 text-lg font-semibold text-ink">Day-by-day schedule</h2>
      <Roadmap />
    </>
  );
}
