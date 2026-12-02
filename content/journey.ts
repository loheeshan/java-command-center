import type { ProgressState } from "@/lib/progress/types";

/**
 * The single start → finish path through the Command Center.
 * Each stage has an explicit, checkable "done when" rule based on recorded activity.
 */
export interface JourneyItem {
  label: string;
  href: string;
  /** lesson id, if this item is a lesson (completion = marked complete) */
  lessonId?: string;
  /** lecture guide id, if this item is a guide (completion = marked finished) */
  guideId?: string;
}

export interface JourneyStage {
  id: string;
  title: string;
  why: string;
  when: string;
  minutes: number;
  items: JourneyItem[];
  doneWhen: string;
  isDone: (p: ProgressState) => boolean;
}

const lessonsDone = (p: ProgressState, ids: string[]) => ids.every((id) => Boolean(p.lessons[id]?.completedAt));
const L = (id: string, label: string): JourneyItem => ({ label, href: `/learn/${id}`, lessonId: id });
const G = (id: string, label: string): JourneyItem => ({ label, href: `/lectures/${id}`, guideId: id });

/** Whether a journey item has been completed (lessons: marked complete; guides: marked finished). */
export const itemDone = (p: ProgressState, i: JourneyItem) =>
  i.lessonId ? Boolean(p.lessons[i.lessonId]?.completedAt) : i.guideId ? p.code[`guide:done:${i.guideId}`] === "1" : false;
const bestLab = (p: ProgressState, project: string) =>
  Math.max(-1, ...p.exams.filter((e) => (e.projectId ?? "dispatch") === project).map((e) => e.total));

export const JOURNEY: JourneyStage[] = [
  {
    id: "start", title: "Start: how Java runs", when: "Thu 18:00", minutes: 15,
    why: "New to Java? Start with the SD2 Lecture 1 guide (no video needed), then the Quick Start: source → javac → bytecode → JVM.",
    items: [G("sd2-1", "SD2 guide: how Java runs, first program"), L("java-quickstart", "Java Quick Start"), { label: "Execution visualizer", href: "/oop-lab#execution" }],
    doneWhen: "Java Quick Start lesson marked complete",
    isDone: (p) => lessonsDone(p, ["java-quickstart"]),
  },
  {
    id: "syntax", title: "Java basics: types, loops, arrays, methods", when: "Thu 18:15", minutes: 30,
    why: "Your SD2 lectures 2–5 as guides, then the exam-focused lessons. Already know the basics? Skim the guides and do the lesson quizzes.",
    items: [G("sd2-2", "SD2 guide: types, operators, if/switch"), G("sd2-3", "SD2 guide: loops & validation"), G("sd2-4", "SD2 guide: arrays, search, sort"), G("sd2-5", "SD2 guide: methods & recursion"), L("java-syntax-bridge", "Variables, types, control flow"), L("methods-arrays-lists", "Methods, arrays, ArrayList")],
    doneWhen: "both lessons complete",
    isDone: (p) => lessonsDone(p, ["java-syntax-bridge", "methods-arrays-lists"]),
  },
  {
    id: "classes", title: "Classes, constructors, encapsulation", when: "Thu 18:45", minutes: 60,
    why: "The basis of every model class in the practical (Week 01 Circle, Lecture 2 Product).",
    items: [G("sd2-8", "SD2 guide: first classes & objects"), G("week-1", "Lecture guide: Week 1 — your first class"), G("lecture-2", "Lecture guide: Lecture 2 — encapsulation"), L("classes-objects", "Classes & objects"), L("constructors-encapsulation", "Constructors & encapsulation"), { label: "Object memory visualizer", href: "/oop-lab#memory" }],
    doneWhen: "both lessons complete",
    isDone: (p) => lessonsDone(p, ["classes-objects", "constructors-encapsulation"]),
  },
  {
    id: "oop", title: "Inheritance, abstraction, polymorphism, interfaces", when: "Thu 20:00", minutes: 90,
    why: "Exam Tasks 1–2 in every paper: complete a subclass with super(...), create a new subclass, override abstract methods.",
    items: [
      G("lecture-4", "Lecture guide: Lecture 4 — inheritance"), G("lecture-5", "Lecture guide: Lecture 5 — polymorphism"),
      L("inheritance-super", "extends & super(...)"), L("abstract-overriding", "Abstract & @Override"),
      L("polymorphism", "Polymorphism"), L("interfaces-enums", "Interfaces & enums"), { label: "OOP Lab (all four visualizers)", href: "/oop-lab" },
    ],
    doneWhen: "all four lessons complete",
    isDone: (p) => lessonsDone(p, ["inheritance-super", "abstract-overriding", "polymorphism", "interfaces-enums"]),
  },
  {
    id: "collections", title: "Collections & sorting", when: "Thu 22:00", minutes: 30,
    why: "Repositories hold Maps and Lists; planners sort with multi-key Comparators.",
    items: [G("lecture-3", "Lecture guide: Lecture 3 — collections"), L("collections-generics", "List, Map, generics"), L("comparator-sorting", "Comparator sorting"), { label: "Sorting visualizer", href: "/algorithms#sorting" }],
    doneWhen: "both lessons complete",
    isDone: (p) => lessonsDone(p, ["collections-generics", "comparator-sorting"]),
  },
  {
    id: "exceptions", title: "Exceptions, validation, overflow", when: "Thu 22:45", minutes: 45,
    why: "The 404 and 400 tasks start here: custom exceptions, boundary validation, long + Math.toIntExact.",
    items: [G("lecture-6", "Lecture guide: Lecture 6 — exceptions"), L("exceptions-validation", "Exceptions & validation"), L("overflow-long", "Overflow-safe arithmetic")],
    doneWhen: "both lessons complete",
    isDone: (p) => lessonsDone(p, ["exceptions-validation", "overflow-long"]),
  },
  {
    id: "algorithm", title: "Greedy algorithm", when: "Thu 22:30", minutes: 15,
    why: "The 'higher difficulty' marks: turning a written specification into filter → sort → select/skip.",
    items: [L("greedy-dispatch", "Greedy dispatch"), { label: "Greedy planner visualizer", href: "/algorithms" }],
    doneWhen: "lesson complete",
    isDone: (p) => lessonsDone(p, ["greedy-dispatch"]),
  },
  {
    id: "spring", title: "Spring Boot REST API", when: "Fri 06:00", minutes: 90,
    why: "40 marks are Spring Boot: controllers, services, injection, GET/POST/DELETE, 201/204/400/404 and the global handler.",
    items: [
      G("lecture-7", "Lecture guide: Lecture 7 — dependency injection"), L("spring-boot-basics", "Spring Boot foundations"), L("spring-rest-params", "@PathVariable, @RequestBody, 201"),
      L("spring-layers-di", "Layers & injection"), L("spring-exception-handling", "Global exception handling"),
      L("rest-crud-extras", "GET by id, DELETE, Optional"), { label: "Request-flow visualizer", href: "/spring-boot" },
    ],
    doneWhen: "all five lessons complete",
    isDone: (p) => lessonsDone(p, ["spring-boot-basics", "spring-rest-params", "spring-layers-di", "spring-exception-handling", "rest-crud-extras"]),
  },
  {
    id: "reading", title: "Read an unfamiliar project", when: "Fri 07:45", minutes: 30,
    why: "On the day you get new code. Practise the 10-minute reading routine and UML.",
    items: [L("starter-project-tour", "Reading a starter project"), L("uml-class-diagrams", "UML class diagrams"), { label: "Starter project explorer", href: "/spring-boot#explorer" }],
    doneWhen: "starter-tour lesson complete",
    isDone: (p) => lessonsDone(p, ["starter-project-tour"]),
  },
  {
    id: "mock-tickets", title: "Guided mock: Ticketing (real-paper shape)", when: "Fri 08:15", minutes: 90,
    why: "Five tasks in the exact shape Lecture 6 describes for the real paper. Hints and reference allowed.",
    items: [{ label: "Open the Ticketing lab", href: "/exam/tickets" }],
    doneWhen: "a lab run scoring ≥ 80/100",
    isDone: (p) => bestLab(p, "tickets") >= 80,
  },
  {
    id: "mock-dispatch", title: "Guided mock: Dispatch (university mock)", when: "Fri 10:00", minutes: 90,
    why: "The university's own mock paper and starter project — includes the greedy planner.",
    items: [{ label: "Open the Dispatch lab", href: "/exam" }],
    doneWhen: "a lab run scoring ≥ 80/100",
    isDone: (p) => bestLab(p, "dispatch") >= 80,
  },
  {
    id: "simulate", title: "Timed 100-minute simulation", when: "Optional — instead of Dispatch, Fri 10:00", minutes: 100,
    why: "Exam conditions: no hints, no reference, the timer keeps running, auto-submit.",
    items: [{ label: "Start the simulator", href: "/exam/simulator" }],
    doneWhen: "one simulation submitted",
    isDone: (p) => p.exams.some((e) => e.mode === "simulator"),
  },
  {
    id: "finish", title: "Repair, revise, viva-ready", when: "Fri 11:30 → 12:00", minutes: 30,
    why: "Fix weak areas, review wrong answers, rehearse the exam-day workflow and explain your code aloud.",
    items: [L("exam-strategy", "Exam-day workflow"), { label: "Due quiz reviews", href: "/quizzes?mode=review" }, { label: "Revision Center", href: "/revision" }],
    doneWhen: "exam-strategy lesson complete and no quiz reviews overdue",
    isDone: (p) => lessonsDone(p, ["exam-strategy"]) && Object.values(p.review).every((r) => r.dueAt > Date.now()),
  },
];

export function journeyStatus(p: ProgressState) {
  const done = JOURNEY.map((s) => s.isDone(p));
  const currentIndex = done.findIndex((d) => !d);
  return { done, currentIndex, finished: currentIndex === -1, completed: done.filter(Boolean).length };
}
