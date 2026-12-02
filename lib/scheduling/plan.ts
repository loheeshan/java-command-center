import type { BlockStatus } from "@/lib/progress/types";

export type BlockKind = "study" | "practice" | "break" | "quiz" | "exam" | "logistics";

export interface StudyBlock {
  id: string;
  day: "Thu" | "Fri";
  start: string; // ISO with +05:30
  end: string;
  title: string;
  kind: BlockKind;
  lessonIds: string[];
  href?: string;
}

const T = (date: string, hm: string) => `${date}T${hm}:00+05:30`;
const THU = "2026-12-03", FRI = "2026-12-04";

/**
 * Compressed plan for the rescheduled practical (Session 1, Fri 4 Dec 2026, 13:30).
 * Prep starts Thu 3 Dec 18:00: Java + OOP + collections/exceptions on Thursday evening,
 * Spring Boot + project reading + mock labs on Friday morning.
 */
export const STUDY_PLAN: StudyBlock[] = [
  { id: "thu-1", day: "Thu", start: T(THU, "18:00"), end: T(THU, "18:45"), title: "Java crash start: how Java runs, syntax, methods, arrays, ArrayList", kind: "study", lessonIds: ["java-quickstart", "java-syntax-bridge", "methods-arrays-lists"] },
  { id: "thu-2", day: "Thu", start: T(THU, "18:45"), end: T(THU, "19:45"), title: "Classes, objects, constructors and encapsulation", kind: "study", lessonIds: ["classes-objects", "constructors-encapsulation"], href: "/oop-lab#memory" },
  { id: "thu-b1", day: "Thu", start: T(THU, "19:45"), end: T(THU, "20:00"), title: "Break", kind: "break", lessonIds: [] },
  { id: "thu-3", day: "Thu", start: T(THU, "20:00"), end: T(THU, "21:30"), title: "OOP core: inheritance, super, abstract/@Override, polymorphism, interfaces (exam Tasks 1–2)", kind: "study", lessonIds: ["inheritance-super", "abstract-overriding", "polymorphism", "interfaces-enums"], href: "/oop-lab" },
  { id: "thu-b2", day: "Thu", start: T(THU, "21:30"), end: T(THU, "22:00"), title: "Dinner break", kind: "break", lessonIds: [] },
  { id: "thu-4", day: "Thu", start: T(THU, "22:00"), end: T(THU, "22:45"), title: "Collections, Comparator sorting and the greedy algorithm", kind: "study", lessonIds: ["collections-generics", "comparator-sorting", "greedy-dispatch"], href: "/algorithms" },
  { id: "thu-5", day: "Thu", start: T(THU, "22:45"), end: T(THU, "23:30"), title: "Exceptions, validation and overflow-safe arithmetic", kind: "study", lessonIds: ["exceptions-validation", "overflow-long"] },
  { id: "thu-6", day: "Thu", start: T(THU, "23:30"), end: T(THU, "23:45"), title: "OOP quiz, then sleep", kind: "quiz", lessonIds: [], href: "/quizzes" },

  { id: "fri-1", day: "Fri", start: T(FRI, "06:00"), end: T(FRI, "07:30"), title: "Spring Boot: layers, injection, REST params, 201/204/400/404, global handler", kind: "study", lessonIds: ["spring-boot-basics", "spring-layers-di", "spring-rest-params", "spring-exception-handling", "rest-crud-extras"], href: "/spring-boot" },
  { id: "fri-b1", day: "Fri", start: T(FRI, "07:30"), end: T(FRI, "07:45"), title: "Breakfast", kind: "break", lessonIds: [] },
  { id: "fri-2", day: "Fri", start: T(FRI, "07:45"), end: T(FRI, "08:15"), title: "Read a starter project + UML (the 10-minute routine)", kind: "study", lessonIds: ["starter-project-tour", "uml-class-diagrams"], href: "/spring-boot#explorer" },
  { id: "fri-3", day: "Fri", start: T(FRI, "08:15"), end: T(FRI, "09:45"), title: "Guided mock: Ticketing project (real-paper shape)", kind: "practice", lessonIds: [], href: "/exam/tickets" },
  { id: "fri-b2", day: "Fri", start: T(FRI, "09:45"), end: T(FRI, "10:00"), title: "Break", kind: "break", lessonIds: [] },
  { id: "fri-4", day: "Fri", start: T(FRI, "10:00"), end: T(FRI, "11:30"), title: "Dispatch mock under exam timing (or the 100-minute simulator; Scheduler, from your upload, if you want a harder paper)", kind: "exam", lessonIds: [], href: "/exam" },
  { id: "fri-5", day: "Fri", start: T(FRI, "11:30"), end: T(FRI, "12:00"), title: "Exam-day workflow + review wrong answers", kind: "quiz", lessonIds: ["exam-strategy"], href: "/quizzes?mode=review" },
  { id: "fri-6", day: "Fri", start: T(FRI, "12:00"), end: T(FRI, "13:30"), title: "Stop heavy learning — eat, travel, logistics", kind: "logistics", lessonIds: [] },
  { id: "fri-exam", day: "Fri", start: T(FRI, "13:30"), end: T(FRI, "15:10"), title: "Lab-Based Practical (Session 1)", kind: "logistics", lessonIds: [] },
];

export type BlockState = "upcoming" | "current" | "done" | "missed" | "skipped" | "unavailable";

export function blockState(b: StudyBlock, now: number, status?: BlockStatus): BlockState {
  if (status === "done") return "done";
  if (status === "skipped") return "skipped";
  if (status === "unavailable") return "unavailable";
  const s = Date.parse(b.start), e = Date.parse(b.end);
  if (now < s) return "upcoming";
  if (now < e) return "current";
  return b.kind === "break" || b.kind === "logistics" ? "done" : "missed";
}

/**
 * Lessons from blocks that were missed/skipped/unavailable and are still incomplete.
 * These are pushed to the front of the recommendation queue.
 */
export function catchUpLessons(now: number, schedule: Record<string, BlockStatus>, completed: Set<string>): string[] {
  const out: string[] = [];
  for (const b of STUDY_PLAN) {
    const st = blockState(b, now, schedule[b.id]);
    if (st === "missed" || st === "skipped" || st === "unavailable") {
      for (const l of b.lessonIds) if (!completed.has(l) && !out.includes(l)) out.push(l);
    }
  }
  return out;
}
