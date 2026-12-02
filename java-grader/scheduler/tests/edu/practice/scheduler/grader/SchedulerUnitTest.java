package edu.practice.scheduler.grader;

import edu.practice.scheduler.dto.CommitRequest;
import edu.practice.scheduler.dto.PlanRequest;
import edu.practice.scheduler.dto.Rejection;
import edu.practice.scheduler.dto.Reservation;
import edu.practice.scheduler.dto.SchedulePlan;
import edu.practice.scheduler.error.CommitConflictException;
import edu.practice.scheduler.error.WorkloadNotFoundException;
import edu.practice.scheduler.model.BatchWorkload;
import edu.practice.scheduler.model.Workload;
import edu.practice.scheduler.repo.WorkloadRepository;
import edu.practice.scheduler.service.SchedulerService;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tasks 1–4 through plain Java calls (no HTTP). */
class SchedulerUnitTest {

    private static SchedulerService service() {
        return new SchedulerService(new WorkloadRepository());
    }

    private static List<Long> ids(List<? extends Workload> ws) {
        List<Long> out = new ArrayList<>();
        for (Workload w : ws) out.add(w.getId());
        return out;
    }

    /** Base scenario: nowTick 0, horizon 6, 6 CPU, 10000 MB. */
    static final PlanRequest BASE = new PlanRequest(0, 6, 6, 10000);
    static final List<Reservation> BASE_SELECTED = List.of(
            new Reservation(2, 0, 2, 4, 6000),
            new Reservation(4, 2, 5, 3, 6000),
            new Reservation(1, 0, 3, 2, 4000),
            new Reservation(3, 3, 5, 2, 2000));

    // ---------- Task 1: BatchWorkload ----------

    @Test
    void t1_constructor_passes_values() {
        BatchWorkload b = new BatchWorkload(7, 2, 512, 4, 3);
        assertEquals(7, b.getId(), "id must reach super(...)");
        assertEquals(2, b.getCpuCores(), "cpuCores must reach super(...)");
        assertEquals(512, b.getMemoryMb(), "memoryMb must reach super(...)");
        assertEquals(4, b.getDurationTicks(), "durationTicks must reach super(...)");
        assertEquals(3, b.getReleaseTick(), "releaseTick must reach super(...)");
    }

    @Test
    void t1_batch_urgency_formula() {
        BatchWorkload b = new BatchWorkload(7, 2, 512, 4, 3);
        assertEquals(100, b.urgencyAt(0), "before release: wait counts as 0");
        assertEquals(100, b.urgencyAt(3), "at release: 100");
        assertEquals(114, b.urgencyAt(10), "waited 7 ticks: 100 + 2 x 7");
    }

    @Test
    void t1_batch_urgency_validation_and_overflow() {
        BatchWorkload b = new BatchWorkload(7, 2, 512, 4, 0);
        assertThrows(IllegalArgumentException.class, () -> b.urgencyAt(-1), "negative nowTick must throw IllegalArgumentException");
        assertEquals(Integer.MAX_VALUE, b.urgencyAt(Integer.MAX_VALUE), "huge nowTick must cap at Integer.MAX_VALUE, not overflow");
    }

    @Test
    void t1_batch_latest_start_max() {
        assertEquals(Integer.MAX_VALUE, new BatchWorkload(1, 1, 1, 1, 0).latestStartTick());
    }

    // ---------- Task 2: DeadlineWorkload, urgency, ranking ----------

    @Test
    void t2_deadline_extends_workload_with_field() throws Exception {
        Class<?> c = SchedulerProbe.deadlineClass();
        assertEquals(Workload.class, c.getSuperclass(), "DeadlineWorkload must extend Workload");
        assertFalse(Modifier.isAbstract(c.getModifiers()), "DeadlineWorkload must be concrete");
        Field f = c.getDeclaredField("deadlineTick");
        assertEquals(int.class, f.getType(), "deadlineTick must be an int");
        assertTrue(Modifier.isPrivate(f.getModifiers()), "deadlineTick must be private");
    }

    @Test
    void t2_deadline_constructor_and_getter() {
        Workload d = SchedulerProbe.deadline(9, 1, 100, 2, 1, 8);
        assertEquals(9, d.getId());
        assertEquals(1, d.getCpuCores());
        assertEquals(100, d.getMemoryMb());
        assertEquals(2, d.getDurationTicks());
        assertEquals(1, d.getReleaseTick());
        assertEquals(8, SchedulerProbe.call(d, "getDeadlineTick"));
    }

    @Test
    void t2_deadline_urgency() {
        Workload d = SchedulerProbe.deadline(2, 4, 6000, 2, 0, 4);
        assertEquals(990, d.urgencyAt(0), "slack 4-0-2 = 2 -> 1000 - 5 x 2");
        assertEquals(1000, d.urgencyAt(2), "no slack left -> 1000");
        assertEquals(1000, d.urgencyAt(5), "slack is never negative -> 1000");
        assertEquals(985, SchedulerProbe.deadline(4, 3, 6000, 3, 1, 6).urgencyAt(0));
        assertThrows(IllegalArgumentException.class, () -> d.urgencyAt(-1), "negative nowTick must throw IllegalArgumentException");
        assertEquals(Integer.MIN_VALUE, SchedulerProbe.deadline(5, 1, 1, 1, 0, Integer.MAX_VALUE).urgencyAt(0),
                "huge slack must cap at Integer.MIN_VALUE, not overflow");
    }

    @Test
    void t2_deadline_latest_start() {
        assertEquals(2, SchedulerProbe.deadline(2, 4, 6000, 2, 0, 4).latestStartTick());
        assertEquals(3, SchedulerProbe.deadline(4, 3, 6000, 3, 1, 6).latestStartTick());
    }

    @Test
    void t2_seeds_2_and_4() {
        WorkloadRepository repo = new WorkloadRepository();
        assertEquals(4, repo.all().size(), "four seeded workloads expected");
        Class<?> c = SchedulerProbe.deadlineClass();
        Workload two = repo.find(2), four = repo.find(4);
        assertNotNull(two, "workload 2 must be seeded");
        assertNotNull(four, "workload 4 must be seeded");
        assertTrue(c.isInstance(two) && c.isInstance(four), "2 and 4 must be DeadlineWorkloads");
        assertEquals(4, SchedulerProbe.call(two, "getDeadlineTick"));
        assertEquals(6, SchedulerProbe.call(four, "getDeadlineTick"));
        assertEquals(6000, two.getMemoryMb());
        assertEquals(3, four.getDurationTicks());
    }

    @Test
    void t2_service_urgency_and_not_found() {
        SchedulerService s = service();
        assertEquals(990, s.urgency(2, 0));
        assertEquals(110, s.urgency(1, 5));
        WorkloadNotFoundException e = assertThrows(WorkloadNotFoundException.class, () -> s.urgency(99, 0),
                "unknown id must throw WorkloadNotFoundException");
        assertTrue(String.valueOf(e.getMessage()).contains("99"));
    }

    @Test
    void t2_ranked_order() {
        SchedulerService s = service();
        assertEquals(List.of(2L, 4L, 1L, 3L), ids(s.ranked(0)), "urgency high -> low, ties (1 and 3 at 100) by id");
        assertEquals(List.of(2L, 4L, 1L, 3L), ids(s.ranked(3)), "2 and 4 both 1000 at tick 3 -> id order");
        assertThrows(IllegalArgumentException.class, () -> s.ranked(-1));
    }

    // ---------- Task 3: preview planner ----------

    @Test
    void t3_validation_rejects_bad_requests() {
        SchedulerService s = service();
        for (PlanRequest bad : List.of(
                new PlanRequest(-1, 6, 6, 10000), new PlanRequest(1_000_001, 6, 6, 10000),
                new PlanRequest(0, 0, 6, 10000), new PlanRequest(0, 25, 6, 10000),
                new PlanRequest(0, 6, 0, 10000), new PlanRequest(0, 6, 65, 10000),
                new PlanRequest(0, 6, 6, 0), new PlanRequest(0, 6, 6, 1_000_001))) {
            assertThrows(IllegalArgumentException.class, () -> s.preview(bad), "must reject " + bad);
        }
        assertDoesNotThrow(() -> s.preview(new PlanRequest(0, 24, 64, 1_000_000)), "upper limits are allowed");
        assertDoesNotThrow(() -> s.preview(new PlanRequest(0, 1, 1, 1)), "lower limits are allowed");
    }

    @Test
    void t3_preview_base_scenario() {
        SchedulePlan p = service().preview(BASE);
        assertEquals(0, p.nowTick());
        assertEquals(6, p.horizon());
        assertEquals(BASE_SELECTED, p.selected(), "selected in ranked order, each at its earliest feasible start");
        assertEquals(List.of(), p.rejected());
    }

    @Test
    void t3_rejection_reasons() {
        SchedulePlan p = service().preview(new PlanRequest(0, 3, 3, 10000));
        assertEquals(List.of(new Reservation(1, 0, 3, 2, 4000)), p.selected());
        assertEquals(List.of(new Rejection(2, "EXCEEDS_CAPACITY"), new Rejection(4, "RELEASE_OUTSIDE_WINDOW"), new Rejection(3, "NO_SLOT")),
                p.rejected(), "rejections in ranked order with the right reason");

        SchedulePlan late = service().preview(new PlanRequest(3, 10, 10, 20000));
        assertEquals(List.of(new Rejection(2, "DEADLINE")), late.rejected(), "job 2 must start by tick 2");
        assertEquals(List.of(4L, 1L, 3L), late.selected().stream().map(Reservation::id).toList());
    }

    @Test
    void t3_capacity_checked_on_every_tick() {
        SchedulePlan p = service().preview(BASE);
        Reservation four = p.selected().stream().filter(r -> r.id() == 4).findFirst().orElseThrow(() -> new AssertionError("job 4 not selected"));
        Reservation three = p.selected().stream().filter(r -> r.id() == 3).findFirst().orElseThrow(() -> new AssertionError("job 3 not selected"));
        assertEquals(2, four.startTick(), "tick 1 is full (job 2 uses 4 of 6 CPUs), so job 4 starts at 2");
        assertEquals(3, three.startTick(), "ticks 1 and 2 have no CPU left for job 3, so it starts at 3");
        assertEquals(5, three.endTickExclusive(), "endTickExclusive = start + duration");
    }

    @Test
    void t3_preview_saves_nothing() {
        SchedulerService s = service();
        SchedulePlan first = s.preview(BASE);
        SchedulePlan second = s.preview(BASE);
        assertEquals(first, second, "a preview must not book anything, so the same preview gives the same plan");
        assertEquals(BASE_SELECTED, second.selected());
    }

    // ---------- Task 4: commit and reservations ----------

    private static CommitRequest commit(String key, PlanRequest r) {
        return new CommitRequest(key, r.nowTick(), r.horizon(), r.cpuCapacity(), r.memoryCapacity());
    }

    @Test
    void t4_commit_saves_reservations() {
        SchedulerService s = service();
        SchedulePlan plan = s.commit(commit("run-1", BASE));
        assertEquals(BASE_SELECTED, plan.selected(), "commit builds the same plan as preview");
        SchedulePlan after = s.preview(BASE);
        assertTrue(after.rejected().contains(new Rejection(2, "NO_SLOT")),
                "after commit the capacity is booked, so job 2 has no slot; got " + after);
    }

    @Test
    void t4_identical_retry_same_plan() {
        SchedulerService s = service();
        SchedulePlan a = s.commit(commit("run-1", BASE));
        SchedulePlan afterOne = s.preview(BASE);
        SchedulePlan b = s.commit(commit("run-1", BASE));
        assertEquals(a, b, "identical retry returns the stored plan");
        assertEquals(afterOne, s.preview(BASE), "identical retry must not book anything again");
    }

    @Test
    void t4_changed_retry_conflict_and_runkey_required() {
        SchedulerService s = service();
        s.commit(commit("run-1", BASE));
        assertThrows(CommitConflictException.class, () -> s.commit(commit("run-1", new PlanRequest(0, 6, 6, 9000))),
                "same runKey with different values -> CommitConflictException");
        assertThrows(IllegalArgumentException.class, () -> s.commit(commit(" ", BASE)), "blank runKey -> IllegalArgumentException");
        assertThrows(IllegalArgumentException.class, () -> s.commit(commit(null, BASE)), "null runKey -> IllegalArgumentException");
        assertThrows(IllegalArgumentException.class, () -> s.commit(commit("run-2", new PlanRequest(0, 0, 6, 10000))), "invalid values -> IllegalArgumentException");
    }

    @Test
    void t4_reservations_sorted() {
        SchedulerService s = service();
        assertEquals(List.of(), s.reservations(), "nothing confirmed yet");
        s.preview(BASE);
        assertEquals(List.of(), s.reservations(), "preview must not confirm anything");
        s.commit(commit("run-1", BASE));
        List<Reservation> expected = List.of(
                new Reservation(1, 0, 3, 2, 4000),
                new Reservation(2, 0, 2, 4, 6000),
                new Reservation(4, 2, 5, 3, 6000),
                new Reservation(3, 3, 5, 2, 2000));
        assertEquals(expected, s.reservations(), "sorted by startTick, then id");
        try {
            s.reservations().clear();
        } catch (UnsupportedOperationException ignored) {
            // an unmodifiable list is fine too
        }
        assertEquals(expected, s.reservations(), "return a copy, not the internal list");
    }
}
