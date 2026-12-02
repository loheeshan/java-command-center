package edu.practice.scheduler.model;

// TASK 2: a job that must finish by deadlineTick.
public class DeadlineWorkload extends Workload {

    // TASK 2 (7 marks): new subclass with deadlineTick field, constructor and getter
    private final int deadlineTick;

    public DeadlineWorkload(long id, int cpuCores, int memoryMb, int durationTicks,
                            int releaseTick, int deadlineTick) {
        super(id, cpuCores, memoryMb, durationTicks, releaseTick);
        this.deadlineTick = deadlineTick;
    }

    public int getDeadlineTick() {
        return deadlineTick;
    }

    // TASK 2 (7 marks): urgency = 1000 - 5 x max(0, deadlineTick - nowTick - durationTicks), safe arithmetic
    @Override
    public int urgencyAt(int nowTick) {
        if (nowTick < 0) {
            throw new IllegalArgumentException("nowTick must not be negative");
        }
        // slack = how many ticks of spare time are left before the job must start
        long slack = Math.max(0L, (long) deadlineTick - nowTick - getDurationTicks());
        long urgency = 1000 - 5 * slack;
        return (int) Math.max(urgency, Integer.MIN_VALUE);
    }

    // TASK 2 (7 marks): latest start = deadlineTick - durationTicks
    @Override
    public int latestStartTick() {
        return deadlineTick - getDurationTicks();
    }
}
