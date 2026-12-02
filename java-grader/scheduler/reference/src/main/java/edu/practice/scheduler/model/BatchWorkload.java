package edu.practice.scheduler.model;

// TASK 1: a normal job that becomes more urgent the longer it waits.
public class BatchWorkload extends Workload {

    // TASK 1 (4 marks): extends Workload, parent constructor sets id, resources, duration, release
    public BatchWorkload(long id, int cpuCores, int memoryMb, int durationTicks, int releaseTick) {
        super(id, cpuCores, memoryMb, durationTicks, releaseTick);
    }

    // TASK 1 (8 marks): urgency = 100 + 2 x max(0, nowTick - releaseTick), no negative nowTick, no overflow
    @Override
    public int urgencyAt(int nowTick) {
        if (nowTick < 0) {
            throw new IllegalArgumentException("nowTick must not be negative");
        }
        // use long so the maths cannot overflow, then cap the answer to an int
        long waited = Math.max(0, (long) nowTick - getReleaseTick());
        long urgency = 100 + 2 * waited;
        return (int) Math.min(urgency, Integer.MAX_VALUE);
    }

    // TASK 1 (6 marks): batch jobs have no deadline, so return the biggest int
    @Override
    public int latestStartTick() {
        return Integer.MAX_VALUE; // a batch job has no deadline
    }
}
