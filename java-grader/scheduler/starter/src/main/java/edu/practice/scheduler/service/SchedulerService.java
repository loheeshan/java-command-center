package edu.practice.scheduler.service;

import edu.practice.scheduler.dto.CommitRequest;
import edu.practice.scheduler.dto.PlanRequest;
import edu.practice.scheduler.dto.Rejection;
import edu.practice.scheduler.dto.Reservation;
import edu.practice.scheduler.dto.SchedulePlan;
import edu.practice.scheduler.error.CommitConflictException;
import edu.practice.scheduler.error.WorkloadNotFoundException;
import edu.practice.scheduler.model.Workload;
import edu.practice.scheduler.repo.WorkloadRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    // TODO Task 2: return the urgency of one workload at nowTick.
    //  Unknown id -> throw new WorkloadNotFoundException(id)  (becomes 404)
    public int urgency(long id, int nowTick) {
        throw new UnsupportedOperationException("TODO Task 2");
    }

    // TODO Task 2: all workloads sorted by urgencyAt(nowTick) HIGH -> LOW, ties by id LOW -> HIGH.
    //  Negative nowTick -> IllegalArgumentException  (becomes 400)
    public List<Workload> ranked(int nowTick) {
        throw new UnsupportedOperationException("TODO Task 2");
    }

    // ---------------- TASK 3 ----------------

    // TODO Task 3: preview a schedule WITHOUT saving anything.
    //  1. validate (IllegalArgumentException -> 400):
    //       nowTick 0..1_000_000, horizon 1..24, cpuCapacity 1..64, memoryCapacity 1..1_000_000
    //  2. booked = a COPY of the confirmed reservations
    //  3. for each workload in ranked(nowTick) order, with windowEnd = nowTick + horizon:
    //       earliest     = max(nowTick, releaseTick)
    //       windowLatest = windowEnd - durationTicks
    //       latest       = min(windowLatest, latestStartTick())
    //       - needs more cpu or memory than the capacity  -> reject "EXCEEDS_CAPACITY"
    //       - earliest > windowLatest                     -> reject "RELEASE_OUTSIDE_WINDOW"
    //       - earliest > latestStartTick()                -> reject "DEADLINE"
    //       - otherwise try start = earliest .. latest; take the FIRST start where, on EVERY tick
    //         start .. start+duration-1, (cpu of booked reservations on that tick + own cpu) <= cpuCapacity
    //         and the same for memory. Reservations are half-open: [startTick, endTickExclusive).
    //         Add it to selected AND booked.  No start fits -> reject "NO_SLOT"
    //  4. return new SchedulePlan(nowTick, horizon, selected, rejected)
    public synchronized SchedulePlan preview(PlanRequest request) {
        throw new UnsupportedOperationException("TODO Task 3");
    }

    // ---------------- TASK 4 ----------------

    // TODO Task 4: commit a plan once per runKey.
    //  - null/blank runKey or invalid values -> IllegalArgumentException (400)
    //  - first time: build the plan exactly like preview, ADD its selected reservations to confirmed,
    //    remember the request and the plan under runKey, return the plan
    //  - same runKey + identical request -> return the stored plan, add nothing
    //  - same runKey + different values  -> throw new CommitConflictException(runKey) (409)
    public synchronized SchedulePlan commit(CommitRequest request) {
        throw new UnsupportedOperationException("TODO Task 4");
    }

    // TODO Task 4: confirmed reservations sorted by startTick, then id. Return a copy.
    public synchronized List<Reservation> reservations() {
        throw new UnsupportedOperationException("TODO Task 4");
    }
}
