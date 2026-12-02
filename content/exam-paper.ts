/**
 * Task text from MODERATE_Mock_Practice_Paper.docx (Emergency Dispatch Energy Planner API),
 * condensed. Hints and lesson links are supplemental.
 */
export interface PaperTask {
  id: string;
  title: string;
  marks: number;
  requirements: string[];
  files: string[];
  hints: string[];
  lessons: string[];
}

const P = "src/main/java/edu/practice/dispatch/";
export const DISPATCH_BASE = P;

export const PAPER_TASKS: PaperTask[] = [
  {
    id: "task1",
    title: "Task 1 — Complete GroundMission methods",
    marks: 18,
    requirements: [
      "1.1 (12) Implement `energyUnits()`: `2 × distanceKm + 5 × loadKg`. Use `long` for intermediate arithmetic and convert safely to `int`; no silent overflow.",
      "1.2 (6) Implement `priority()`: medical → 3, otherwise → 1. Correctly override the abstract parent method.",
      "The constructor and `isMedical()` are already complete.",
    ],
    files: [P + "model/GroundMission.java", P + "model/DispatchMission.java"],
    hints: ["Delete the `throw new UnsupportedOperationException(...)` lines.", "`long energy = 2L * getDistanceKm() + 5L * getLoadKg(); return Math.toIntExact(energy);`", "`return medical ? 3 : 1;` — `medical` is a field of this class, so you can read it directly."],
    lessons: ["abstract-overriding", "overflow-long"],
  },
  {
    id: "task2",
    title: "Task 2 — AirMission and dispatch planning",
    marks: 22,
    requirements: [
      "2.1 (7) Create `AirMission` in the model package extending `DispatchMission`, with `windPenalty` and `critical` fields, a constructor using `super(...)`, and getters.",
      "2.2 (7) Override both abstract methods. Energy = `3 × distanceKm + 8 × loadKg + 2 × windPenalty` (long → safe int). Priority 5 if critical, else 2.",
      "Seed `AirMission(103, 8, 1, 3, true)` in the repository's seed section (no duplicate GroundMissions).",
      "2.3 (8) `DispatchService.plan(capacity, urgentOnly)`: urgentOnly keeps only priority ≥ 3; sort priority DESC, energy ASC, ID ASC; traverse everything; select if it fits, else add the ID to skipped and continue. Filtered missions appear in neither list. No concrete subclass type checks.",
      "`DispatchPlan.selected` holds `PlanLine(id, type, priority, energyUnits)`; `skipped` holds IDs.",
    ],
    files: [P + "model/AirMission.java", P + "repository/MissionRepository.java", P + "service/DispatchService.java", P + "model/DispatchPlan.java", P + "model/PlanLine.java"],
    hints: [
      "Use the New file button: `model/AirMission.java`, package `edu.practice.dispatch.model`.",
      "Constructor: `super(id, distanceKm, loadKg);` first, then assign the two own fields.",
      "Copy `repo.all()` into a new `ArrayList` while filtering — `all()` returns an unmodifiable list.",
      "Fits test: `energy <= capacity - used`. The else branch adds to skipped (no break).",
      "PlanLine type: `mission.getClass().getSimpleName()`.",
    ],
    lessons: ["inheritance-super", "polymorphism", "comparator-sorting", "greedy-dispatch"],
  },
  {
    id: "task3",
    title: "Task 3 — Validation, lookup and error handling",
    marks: 20,
    requirements: [
      "3.1 (6) `energy(id)` returns `energyUnits()` for the mission; unknown ID → `MissionNotFoundException`.",
      "3.2 (7) `addAir(NewAirMission)`: ID 1–10,000; distanceKm 1–10,000; loadKg 0–10,000; windPenalty 0–10,000; reject duplicate IDs; calculate energy before saving; never save invalid missions; invalid → `IllegalArgumentException`.",
      "3.3 (7) Reject capacity ≤ 0. In `GlobalExceptionHandler`: `IllegalArgumentException` → 400 with `ErrorResponse(\"BAD_REQUEST\", message)`; `MissionNotFoundException` → 404 with `NOT_FOUND`. Never 200 for an error.",
    ],
    files: [P + "service/DispatchService.java", P + "exception/GlobalExceptionHandler.java", P + "exception/MissionNotFoundException.java", P + "exception/ErrorResponse.java", P + "model/NewAirMission.java"],
    hints: [
      "`DispatchMission m = repo.find(id); if (m == null) throw new MissionNotFoundException(id);`",
      "Range check pattern: `if (x < 1 || x > 10000) throw new IllegalArgumentException(\"...\");`",
      "Handler method: `@ExceptionHandler(MissionNotFoundException.class) public ResponseEntity<ErrorResponse> nf(MissionNotFoundException e) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(\"NOT_FOUND\", e.getMessage())); }`",
      "The starter's handler file already imports `org.springframework.http.*` and `web.bind.annotation.*`.",
    ],
    lessons: ["exceptions-validation", "spring-exception-handling", "collections-generics"],
  },
  {
    id: "task4",
    title: "Task 4 — Expose three REST operations",
    marks: 20,
    requirements: [
      "4.1 (5) `GET /missions/{id}/energy` → `{\"energyUnits\":39}` for mission 101.",
      "4.2 (5) `POST /missions/air` accepts a `NewAirMission` JSON body and returns **201 Created** with the created AirMission.",
      "4.3 (10) `GET /missions/plan?capacity=60&urgentOnly=false` returns a `DispatchPlan`; `urgentOnly` defaults to false.",
      "Keep the supplied `GET /missions`. Controllers delegate to `DispatchService`.",
    ],
    files: [P + "controller/DispatchController.java"],
    hints: [
      "`@GetMapping(\"/{id}/energy\") public Map<String, Integer> energy(@PathVariable(\"id\") long id) { return Map.of(\"energyUnits\", service.energy(id)); }`",
      "`@PostMapping(\"/air\") @ResponseStatus(HttpStatus.CREATED)` — the controller already imports `org.springframework.http.*`.",
      "`@RequestParam(name = \"urgentOnly\", defaultValue = \"false\") boolean urgentOnly`",
    ],
    lessons: ["spring-rest-params", "spring-boot-basics"],
  },
  {
    id: "sectionB",
    title: "Section B — Functional checks (running application)",
    marks: 20,
    requirements: [
      "B1 GroundMission 101: 39 energy, priority 3 (3)",
      "B2 AirMission 103: 38 energy, priority 5 (3)",
      "B3 capacity 60 → selected [103,102], skipped [101] (3)",
      "B4 capacity 60, urgentOnly → selected [103], skipped [101], 102 in neither (3)",
      "B5 capacity ≤ 0 / invalid POST → 400 BAD_REQUEST; unknown ID → 404 NOT_FOUND (4)",
      "B6 POST 104 → 201; GET /missions includes 104; capacity 125 → [103,101,104,102], used 125, remaining 0 (4)",
    ],
    files: [],
    hints: ["Section B is only scored when the whole application compiles and starts."],
    lessons: ["spring-boot-basics", "exam-strategy"],
  },
];

const T = "src/main/java/edu/practice/tickets/";
export const TICKETS_BASE = T;

/** Original practice paper in the shape of the Lecture 6 mock briefing (marks 18/22/16/14/10 + 20). */
export const TICKET_TASKS: PaperTask[] = [
  {
    id: "task1",
    title: "Task 1 — Complete StandardTicket",
    marks: 18,
    requirements: [
      "Add a `private String seatRow` field and `getSeatRow()`.",
      "Add a constructor `(Long id, String eventName, double basePrice, String seatRow)` that calls `super(id, eventName, basePrice)` and then sets `seatRow`.",
      "Implement `getSummary()` → `\"Standard: <eventName>, row <seatRow>\"`, e.g. `Standard: Jazz Night, row C`.",
      "In the repository seeds, give ticket 1 row `\"C\"` and ticket 2 row `\"F\"`.",
    ],
    files: [T + "model/StandardTicket.java", T + "model/Ticket.java", T + "repository/TicketRepository.java"],
    hints: ["`eventName` is private in Ticket — use `getEventName()`.", "`super(id, eventName, basePrice);` must be the first line.", "Remember `@Override` on `getSummary()`."],
    lessons: ["inheritance-super", "abstract-overriding"],
  },
  {
    id: "task2",
    title: "Task 2 — Create VipTicket",
    marks: 22,
    requirements: [
      "Create `model/VipTicket.java` extending `Ticket`, with a `private boolean loungeAccess` field and `isLoungeAccess()`.",
      "Two constructors: a public no-arg one (needed for JSON) and `(Long id, String eventName, double basePrice, boolean loungeAccess)` using `super(...)`.",
      "`getSummary()` → `\"VIP: <eventName>, lounge access\"` or `\"VIP: <eventName>, no lounge\"`.",
      "Seed `new VipTicket(3L, \"Jazz Night\", 120.0, true)` in the repository.",
    ],
    files: [T + "model/VipTicket.java", T + "repository/TicketRepository.java"],
    hints: ["Use New class → model → `VipTicket`.", "The no-arg constructor can simply call `super();` (Ticket has a protected no-arg constructor).", "`return loungeAccess ? \"VIP: \" + getEventName() + \", lounge access\" : \"VIP: \" + getEventName() + \", no lounge\";`"],
    lessons: ["inheritance-super", "polymorphism"],
  },
  {
    id: "task3",
    title: "Task 3 — Not found → 404",
    marks: 16,
    requirements: [
      "Create `exception/TicketNotFoundException` (unchecked) whose message names the id, e.g. `Ticket not found with id 999`.",
      "`TicketService.getById(id)` returns the ticket or throws it — the repository returns `Optional<Ticket>`.",
      "Add an `@ExceptionHandler` in `GlobalExceptionHandler` returning **404** with `new ErrorResponse(404, message)`.",
    ],
    files: [T + "service/TicketService.java", T + "exception/GlobalExceptionHandler.java", T + "exception/ErrorResponse.java", T + "repository/TicketRepository.java"],
    hints: ["`extends RuntimeException` and `super(\"Ticket not found with id \" + id);`", "`return repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));`", "`return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(404, e.getMessage()));`"],
    lessons: ["rest-crud-extras", "spring-exception-handling", "exceptions-validation"],
  },
  {
    id: "task4",
    title: "Task 4 — Two endpoints",
    marks: 14,
    requirements: [
      "`GET /tickets/{id}` returns one ticket (200) — unknown ids reach your 404 handler.",
      "`POST /tickets/vip` takes a `NewVipTicket` JSON body, creates a `VipTicket` with a null id, saves it (the repository assigns the id) and returns it with **201 Created**.",
      "No try/catch in the controller.",
    ],
    files: [T + "controller/TicketController.java", T + "service/TicketService.java", T + "model/NewVipTicket.java"],
    hints: ["`@GetMapping(\"/{id}\") public Ticket one(@PathVariable(\"id\") Long id)`", "`@PostMapping(\"/vip\") @ResponseStatus(HttpStatus.CREATED)`", "In the service: `return repository.save(new VipTicket(null, r.getEventName(), r.getBasePrice(), r.isLoungeAccess()));`"],
    lessons: ["spring-rest-params", "rest-crud-extras"],
  },
  {
    id: "task5",
    title: "Task 5 — Invalid data → 400",
    marks: 10,
    requirements: [
      "Create `exception/InvalidTicketException` (unchecked).",
      "In `createVip`, reject a missing/blank `eventName` and a `basePrice` that is ≤ 0 or > 10000 — **before** saving anything.",
      "Write a second handler from scratch: `InvalidTicketException` → **400** with an `ErrorResponse` message.",
    ],
    files: [T + "service/TicketService.java", T + "exception/GlobalExceptionHandler.java"],
    hints: ["`if (r.getEventName() == null || r.getEventName().isBlank()) throw new InvalidTicketException(\"eventName must not be blank.\");`", "Price rule: `if (r.getBasePrice() <= 0 || r.getBasePrice() > 10000) ...`", "Copy the shape of your 404 handler, change the type and status."],
    lessons: ["exceptions-validation", "spring-exception-handling"],
  },
  {
    id: "sectionB",
    title: "Section B — Functional checks",
    marks: 20,
    requirements: [
      "B1 GET /tickets → 200 with seeds 1, 2, 3; Standard and VIP summaries read differently (4)",
      "B2 GET /tickets/3 → 200 (3)",
      "B3 unknown id → 404, not 500 and not an empty 200 (3)",
      "B4 the 404 body's message names the missing id (3)",
      "B5 valid POST → 201, saved with a new id, retrievable by GET (4)",
      "B6 invalid POST → 400 with a message, and nothing saved (3)",
    ],
    files: [],
    hints: ["Section B only runs when the whole application compiles and starts."],
    lessons: ["spring-boot-basics", "exam-strategy"],
  },
];

const S = "src/main/java/edu/practice/scheduler/";
export const SCHEDULER_BASE = S;

/**
 * Multi-Resource Workload Scheduling API — from the uploaded scheduler-practice-solution.zip.
 * Its question paper was not uploaded, so this text is written from the solution's TASK comments.
 * Marks: the solution's 18/37/25/41 scaled to 80 for Section A, + 20 for Section B.
 */
export const SCHEDULER_TASKS: PaperTask[] = [
  {
    id: "task1",
    title: "Task 1 — Complete BatchWorkload",
    marks: 12,
    requirements: [
      "Fix the constructor so it passes `id, cpuCores, memoryMb, durationTicks, releaseTick` to `super(...)` (they are all 0 right now).",
      "`urgencyAt(nowTick)` = `100 + 2 × max(0, nowTick − releaseTick)`. A negative `nowTick` throws `IllegalArgumentException`.",
      "No overflow: do the maths in `long` and cap the answer at `Integer.MAX_VALUE`.",
      "`latestStartTick()` returns `Integer.MAX_VALUE`: a batch job has no deadline.",
    ],
    files: [S + "model/BatchWorkload.java", S + "model/Workload.java"],
    hints: [
      "`super(id, cpuCores, memoryMb, durationTicks, releaseTick);`",
      "`long waited = Math.max(0, (long) nowTick - getReleaseTick());` then `long u = 100 + 2 * waited;`",
      "`return (int) Math.min(u, Integer.MAX_VALUE);`",
    ],
    lessons: ["inheritance-super", "abstract-overriding", "overflow-long"],
  },
  {
    id: "task2",
    title: "Task 2 — DeadlineWorkload, urgency and ranking",
    marks: 24,
    requirements: [
      "Create `model/DeadlineWorkload.java` extending `Workload` with a `private final int deadlineTick`, a constructor `(long id, int cpuCores, int memoryMb, int durationTicks, int releaseTick, int deadlineTick)` using `super(...)`, and `getDeadlineTick()`.",
      "`urgencyAt(nowTick)` = `1000 − 5 × slack`, where `slack = max(0, deadlineTick − nowTick − durationTicks)`. Negative `nowTick` → `IllegalArgumentException`. Use `long` and cap at `Integer.MIN_VALUE`.",
      "`latestStartTick()` = `deadlineTick − durationTicks`.",
      "Seed jobs 2 `(cpu 4, 6000 MB, duration 2, release 0, deadline 4)` and 4 `(cpu 3, 6000 MB, duration 3, release 1, deadline 6)` in the repository.",
      "`SchedulerService.urgency(id, nowTick)`: unknown id → `WorkloadNotFoundException`.",
      "`SchedulerService.ranked(nowTick)`: all workloads by urgency high → low, ties by id low → high. Negative `nowTick` → `IllegalArgumentException`.",
    ],
    files: [S + "model/DeadlineWorkload.java", S + "repo/WorkloadRepository.java", S + "service/SchedulerService.java"],
    hints: [
      "New class → model → `DeadlineWorkload`.",
      "`long slack = Math.max(0L, (long) deadlineTick - nowTick - getDurationTicks());`",
      "`list.sort(Comparator.comparingInt((Workload w) -> w.urgencyAt(nowTick)).reversed().thenComparing(Workload::getId));`",
      "At nowTick 0 the ranking is 2 (990), 4 (985), 1 (100), 3 (100).",
    ],
    lessons: ["inheritance-super", "polymorphism", "comparator-sorting", "exceptions-validation"],
  },
  {
    id: "task3",
    title: "Task 3 — Preview planner",
    marks: 17,
    requirements: [
      "Validate: `nowTick` 0..1 000 000, `horizon` 1..24, `cpuCapacity` 1..64, `memoryCapacity` 1..1 000 000. Otherwise throw `IllegalArgumentException`.",
      "Work on a **copy** of the confirmed reservations. `preview` never saves anything.",
      "For each job in `ranked(nowTick)` order: `earliest = max(nowTick, releaseTick)`, `windowLatest = nowTick + horizon − duration`, `latest = min(windowLatest, latestStartTick())`.",
      "Reject with `EXCEEDS_CAPACITY` (needs more CPU/memory than the capacity), then `RELEASE_OUTSIDE_WINDOW` (`earliest > windowLatest`), then `DEADLINE` (`earliest > latestStartTick()`).",
      "Otherwise take the first start in `earliest..latest` where CPU and memory fit on **every** tick of the job (reservations are `[startTick, endTickExclusive)`). Book it, or reject with `NO_SLOT`.",
      "Return `new SchedulePlan(nowTick, horizon, selected, rejected)`.",
    ],
    files: [S + "service/SchedulerService.java", S + "dto/PlanRequest.java", S + "dto/SchedulePlan.java", S + "dto/Reservation.java", S + "dto/Rejection.java"],
    hints: [
      "Write two private helpers: `validate(PlanRequest)` and `fits(Workload, start, booked, request)`.",
      "`fits`: for each tick, add up `cpuCores`/`memoryMb` of every booked reservation with `tick >= startTick && tick < endTickExclusive`.",
      "Expected for `{nowTick 0, horizon 6, cpu 6, memory 10000}`: 2@0, 4@2, 1@0, 3@3, nothing rejected.",
    ],
    lessons: ["greedy-dispatch", "collections-generics", "exceptions-validation"],
  },
  {
    id: "task4",
    title: "Task 4 — Commit, reservations, endpoints and errors",
    marks: 27,
    requirements: [
      "`commit(CommitRequest)`: blank/null `runKey` → 400. First use of a key builds the plan, books its reservations and stores the request + plan. Identical retry → the stored plan, nothing booked. Same key with different values → `CommitConflictException`.",
      "`reservations()`: a copy of the confirmed reservations sorted by `startTick`, then `id`.",
      "Controller: `GET /api/workloads/{id}/urgency?nowTick=` → `{id, nowTick, urgency}`; `GET /ranked?nowTick=`; `POST /preview`; `POST /commit`; `GET /reservations`. No try/catch.",
      "`ApiExceptionHandler`: `ApiError(code, message)` with 400 `BAD_REQUEST` (IllegalArgumentException, unreadable JSON, missing/mistyped parameter), 404 `NOT_FOUND`, 409 `CONFLICT`.",
    ],
    files: [S + "service/SchedulerService.java", S + "controller/SchedulerController.java", S + "error/ApiExceptionHandler.java", S + "dto/CommitRequest.java", S + "dto/ApiError.java"],
    hints: [
      "Records have `equals` built in: `commitRequests.get(key).equals(request)`.",
      "`confirmed.addAll(plan.selected());` only in commit.",
      "`@ExceptionHandler(WorkloadNotFoundException.class) public ResponseEntity<ApiError> notFound(WorkloadNotFoundException e) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(\"NOT_FOUND\", e.getMessage())); }`",
    ],
    lessons: ["spring-rest-params", "spring-exception-handling", "rest-crud-extras"],
  },
  {
    id: "sectionB",
    title: "Section B — Functional checks",
    marks: 20,
    requirements: [
      "B1 GET /api/workloads → 200 with workloads 1–4 (3)",
      "B2 GET /api/workloads/4/urgency?nowTick=0 → 200 `{id 4, nowTick 0, urgency 985}` (3)",
      "B3 GET /api/workloads/ranked?nowTick=0 → [2, 4, 1, 3] (3)",
      "B4 POST /preview → correct plan; tight capacity gives the right rejection reasons (3)",
      "B5 POST /commit → booked, GET /reservations sorted; identical retry changes nothing (4)",
      "B6 invalid input → 400 ApiError (not 500), nothing booked (4)",
    ],
    files: [],
    hints: ["Section B only runs when the whole application compiles and starts."],
    lessons: ["spring-boot-basics", "exam-strategy"],
  },
];
