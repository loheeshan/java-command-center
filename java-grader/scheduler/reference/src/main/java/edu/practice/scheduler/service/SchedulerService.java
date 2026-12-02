package edu.practice.scheduler.service;

import edu.practice.scheduler.model.*;
import edu.practice.scheduler.dto.*;
import edu.practice.scheduler.repo.*;
import edu.practice.scheduler.error.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class SchedulerService {

    private final WorkloadRepository repo;

    // confirmed reservations (only commit() changes this list)
    private final List<Reservation> confirmed = new ArrayList<>();
    // runKey -> the request and the plan that were stored the first time
    private final Map<String, CommitRequest> commitRequests = new HashMap<>();
    private final Map<String, SchedulePlan> commitPlans = new HashMap<>();

    public SchedulerService(WorkloadRepository repo) {
        this.repo = repo;
    }

    public Collection<Workload> all() {
        return repo.all();
    }

    // ---------------- TASK 2 ----------------
    // TASK 2 (8 marks): urgency of one job, 404 if the ID does not exist
    public int urgency(long id, int nowTick) {
        Workload w = repo.find(id);
        if (w == null) {
            throw new WorkloadNotFoundException(id);
        }
        return w.urgencyAt(nowTick);
    }

    // TASK 2 (8 marks): rank all jobs by urgency DESC, then ID ASC
    public List<Workload> ranked(int nowTick) {
        if (nowTick < 0) {
            throw new IllegalArgumentException("nowTick must not be negative");
        }
        List<Workload> list = new ArrayList<>(repo.all());
        // urgency high -> low (reversed), then ID low -> high
        list.sort(
                Comparator.comparingInt((Workload w) -> w.urgencyAt(nowTick))
                        .reversed()
                        .thenComparing(Workload::getId)
        );
        return list;
    }

    // ---------------- TASK 3 ----------------
    // TASK 3 (5 marks): validate the request, bad values -> 400
    private void validate(PlanRequest r) {
        if (r.nowTick() < 0 || r.nowTick() > 1_000_000) {
            throw new IllegalArgumentException("nowTick must be between 0 and 1000000");
        }
        if (r.horizon() < 1 || r.horizon() > 24) {
            throw new IllegalArgumentException("horizon must be between 1 and 24");
        }
        if (r.cpuCapacity() < 1 || r.cpuCapacity() > 64) {
            throw new IllegalArgumentException("cpuCapacity must be between 1 and 64");
        }
        if (r.memoryCapacity() < 1 || r.memoryCapacity() > 1_000_000) {
            throw new IllegalArgumentException("memoryCapacity must be between 1 and 1000000");
        }
    }

    // Does a job fit on EVERY tick from start to start+duration-1 ?
    // "booked" = confirmed reservations + reservations chosen so far in this preview
    // TASK 3 (5 marks): CPU and memory must be OK on every tick (confirmed + chosen in this preview)
    private boolean fits(Workload w, int start, List<Reservation> booked, PlanRequest r) {
        for (int tick = start; tick < start + w.getDurationTicks(); tick++) {
            int cpuUsed = 0;
            int memUsed = 0;
            for (Reservation b : booked) {
                // half-open interval [startTick, endTickExclusive)
                if (tick >= b.startTick() && tick < b.endTickExclusive()) {
                    cpuUsed += b.cpuCores();
                    memUsed += b.memoryMb();
                }
            }
            if (cpuUsed + w.getCpuCores() > r.cpuCapacity()) {
                return false;
            }
            if (memUsed + w.getMemoryMb() > r.memoryCapacity()) {
                return false;
            }
        }
        return true;
    }

    // builds a plan without changing any stored data
    // TASK 3 (5 + 5 marks): ranked order, earliest/latest start, earliest feasible slot,
    // selected + rejected lists. Works on a copy, so nothing saved is changed.
    private SchedulePlan buildPlan(PlanRequest r) {
        validate(r);

        List<Reservation> booked = new ArrayList<>(confirmed); // a COPY
        List<Reservation> selected = new ArrayList<>();
        List<Rejection> rejected = new ArrayList<>();
        int windowEnd = r.nowTick() + r.horizon();

        // TASK 3: process the jobs in ranked order
        for (Workload w : ranked(r.nowTick())) {
            int earliest = Math.max(r.nowTick(), w.getReleaseTick());
            int windowLatest = windowEnd - w.getDurationTicks();
            int latest = Math.min(windowLatest, w.latestStartTick());

            if (w.getCpuCores() > r.cpuCapacity() || w.getMemoryMb() > r.memoryCapacity()) {
                rejected.add(new Rejection(w.getId(), "EXCEEDS_CAPACITY"));
                continue;
            }
            if (earliest > windowLatest) {
                rejected.add(new Rejection(w.getId(), "RELEASE_OUTSIDE_WINDOW"));
                continue;
            }
            if (earliest > w.latestStartTick()) {
                rejected.add(new Rejection(w.getId(), "DEADLINE"));
                continue;
            }

            // TASK 3: search the earliest start tick that fits
            boolean placed = false;
            for (int start = earliest; start <= latest; start++) {
                if (fits(w, start, booked, r)) {
                    Reservation res = new Reservation(w.getId(), start,
                            start + w.getDurationTicks(), w.getCpuCores(), w.getMemoryMb());
                    selected.add(res);
                    booked.add(res);
                    placed = true;
                    break;
                }
            }
            if (!placed) {
                rejected.add(new Rejection(w.getId(), "NO_SLOT"));
            }
        }
        return new SchedulePlan(r.nowTick(), r.horizon(), selected, rejected);
    }

    // TASK 3 (5 marks): preview only, never saves anything
    public synchronized SchedulePlan preview(PlanRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }
        return buildPlan(request);
    }

    // ---------------- TASK 4 ----------------
    // TASK 4 (4 + 7 marks): commit once per runKey; identical retry returns the same plan; changed request -> 409
    public synchronized SchedulePlan commit(CommitRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }
        if (request.runKey() == null || request.runKey().isBlank()) {
            throw new IllegalArgumentException("runKey is required");
        }
        validate(request.asPlanRequest());

        String key = request.runKey();
        if (commitRequests.containsKey(key)) {
            if (commitRequests.get(key).equals(request)) {
                return commitPlans.get(key);          // identical retry: same plan, nothing added
            }
            throw new CommitConflictException(key);   // same key, different values
        }

        SchedulePlan plan = buildPlan(request.asPlanRequest());
        confirmed.addAll(plan.selected());            // save the reservations
        commitRequests.put(key, request);
        commitPlans.put(key, plan);
        return plan;
    }

    // TASK 4 (5 marks): confirmed reservations in a fixed order (start tick, then ID)
    public synchronized List<Reservation> reservations() {
        List<Reservation> copy = new ArrayList<>(confirmed);
        copy.sort(Comparator.comparingInt(Reservation::startTick)
                .thenComparingLong(Reservation::id));
        return copy;
    }
}
