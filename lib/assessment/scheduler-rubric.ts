import type { CodeFlag, RubricTask } from "./dispatch-rubric";

/**
 * Multi-Resource Workload Scheduling practice project (from the uploaded scheduler-practice-solution.zip).
 * The question paper was not uploaded; the solution's comments give per-task marks totalling 121
 * (Task 1: 18, Task 2: 37, Task 3: 25, Task 4: 41). They are scaled to 80 for Section A, with
 * Section B worth 20 like the other mocks.
 */
export const SCHEDULER_RUBRIC: RubricTask[] = [
  {
    id: "task1", section: "A", title: "Task 1 — Complete BatchWorkload", marks: 12, skills: ["oop", "exceptions"],
    items: [
      { test: "t1_constructor_passes_values", marks: 3, label: "constructor passes all five values to super(...)" },
      { test: "t1_batch_urgency_formula", marks: 4, label: "urgency = 100 + 2 × max(0, nowTick − releaseTick)" },
      { test: "t1_batch_urgency_validation_and_overflow", marks: 2, label: "negative nowTick → IllegalArgumentException; huge values cap, no overflow" },
      { test: "t1_batch_latest_start_max", marks: 3, label: "latestStartTick() → Integer.MAX_VALUE" },
    ],
  },
  {
    id: "task2", section: "A", title: "Task 2 — DeadlineWorkload, urgency, ranking", marks: 24, skills: ["oop", "collections"],
    items: [
      { test: "t2_deadline_extends_workload_with_field", marks: 4, label: "DeadlineWorkload extends Workload, private int deadlineTick" },
      { test: "t2_deadline_constructor_and_getter", marks: 3, label: "6-arg constructor with super(...) + getDeadlineTick()" },
      { test: "t2_deadline_urgency", marks: 4, label: "urgency = 1000 − 5 × slack, slack ≥ 0, safe arithmetic" },
      { test: "t2_deadline_latest_start", marks: 3, label: "latestStartTick() = deadlineTick − durationTicks" },
      { test: "t2_seeds_2_and_4", marks: 2, label: "deadline jobs 2 and 4 seeded" },
      { test: "t2_service_urgency_and_not_found", marks: 4, label: "service urgency; unknown id → WorkloadNotFoundException" },
      { test: "t2_ranked_order", marks: 4, label: "ranked: urgency DESC, then id ASC; negative nowTick rejected" },
    ],
  },
  {
    id: "task3", section: "A", title: "Task 3 — Preview planner", marks: 17, skills: ["algorithms", "exceptions"],
    items: [
      { test: "t3_validation_rejects_bad_requests", marks: 3, label: "range validation → IllegalArgumentException" },
      { test: "t3_preview_base_scenario", marks: 5, label: "ranked order, earliest feasible start, selected list" },
      { test: "t3_rejection_reasons", marks: 4, label: "EXCEEDS_CAPACITY / RELEASE_OUTSIDE_WINDOW / DEADLINE / NO_SLOT" },
      { test: "t3_capacity_checked_on_every_tick", marks: 2, label: "CPU + memory checked on every tick (half-open intervals)" },
      { test: "t3_preview_saves_nothing", marks: 3, label: "preview works on a copy and saves nothing" },
    ],
  },
  {
    id: "task4", section: "A", title: "Task 4 — Commit, reservations, endpoints, errors", marks: 27, skills: ["spring", "rest", "exceptions"],
    items: [
      { test: "t4_commit_saves_reservations", marks: 4, label: "commit books the plan's reservations" },
      { test: "t4_identical_retry_same_plan", marks: 4, label: "identical retry → same plan, nothing booked again" },
      { test: "t4_changed_retry_conflict_and_runkey_required", marks: 3, label: "changed retry → CommitConflictException; runKey required" },
      { test: "t4_reservations_sorted", marks: 3, label: "reservations sorted by startTick, then id (a copy)" },
      { test: "t4_endpoints_mapped", marks: 3, label: "five endpoints mapped in the controller" },
      { test: "t4_handler_404", marks: 4, label: "handler: unknown id → 404 ApiError NOT_FOUND" },
      { test: "t4_handler_400", marks: 3, label: "handler: bad input / bad JSON / missing param → 400 BAD_REQUEST" },
      { test: "t4_handler_409", marks: 3, label: "handler: conflicting commit → 409 CONFLICT" },
    ],
  },
  {
    id: "sectionB", section: "B", title: "Section B — Functional checks", marks: 20, skills: ["rest", "exam"],
    items: [
      { test: "b1_get_all_200_four_workloads", marks: 3, label: "GET /api/workloads → 200 with 4 workloads" },
      { test: "b2_urgency_endpoint_200", marks: 3, label: "GET /{id}/urgency → 200 {id, nowTick, urgency}" },
      { test: "b3_ranked_endpoint_order", marks: 3, label: "GET /ranked?nowTick=0 → [2, 4, 1, 3]" },
      { test: "b4_preview_endpoint_200", marks: 3, label: "POST /preview → correct plan and reasons" },
      { test: "b5_commit_then_reservations", marks: 4, label: "POST /commit → booked; retry is idempotent" },
      { test: "b6_invalid_input_400_not_500", marks: 4, label: "invalid input → 400, not 500, nothing booked" },
    ],
  },
];

/** Advisory flags for the scheduler project (never scored). */
export function reviewSchedulerCode(files: Record<string, string>): CodeFlag[] {
  const flags: CodeFlag[] = [];
  const strip = (s: string) => s.replace(/\/\*[\s\S]*?\*\//g, "").replace(/\/\/.*$/gm, "");
  const find = (suffix: string) => Object.entries(files).find(([p]) => p.endsWith(suffix));

  const ctrl = find("controller/SchedulerController.java");
  if (ctrl && /\btry\s*\{/.test(strip(ctrl[1]))) flags.push({ file: ctrl[0], severity: "warn", message: "try/catch in the controller hides exceptions from ApiExceptionHandler." });
  for (const name of ["model/BatchWorkload.java", "model/DeadlineWorkload.java"]) {
    const f = find(name);
    if (!f) continue;
    const c = strip(f[1]);
    if ((c.match(/@Override/g) ?? []).length < 2) flags.push({ file: f[0], severity: "warn", message: "Put @Override on both urgencyAt() and latestStartTick()." });
    if (/urgencyAt[\s\S]*\bint\s+\w+\s*=\s*[^;]*\*/.test(c) && !/\blong\b/.test(c)) flags.push({ file: f[0], severity: "warn", message: "Multiplying ints can overflow. Do the maths in long, then clamp to the int range." });
    if (/private\s+(final\s+)?(long|int)\s+(id|cpuCores|memoryMb|durationTicks|releaseTick)\b/.test(c)) flags.push({ file: f[0], severity: "warn", message: "This subclass re-declares a field that already exists in Workload. Use super(...) and the inherited getters." });
  }
  const svc = find("service/SchedulerService.java");
  if (svc) {
    const c = strip(svc[1]);
    if (/instanceof\s+(Batch|Deadline)Workload/.test(c)) flags.push({ file: svc[0], severity: "warn", message: "instanceof in the service: call the overridden urgencyAt()/latestStartTick() instead (polymorphism)." });
  }
  const handler = find("error/ApiExceptionHandler.java");
  if (handler && (strip(handler[1]).match(/@ExceptionHandler/g) ?? []).length < 3)
    flags.push({ file: handler[0], severity: "info", message: "The handler should end up with three @ExceptionHandler methods (400, 404, 409)." });
  return flags;
}
