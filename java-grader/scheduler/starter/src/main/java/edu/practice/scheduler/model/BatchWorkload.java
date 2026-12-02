package edu.practice.scheduler.model;

// TASK 1: a normal job that becomes more urgent the longer it waits.
public class BatchWorkload extends Workload {

    // TODO Task 1: pass the real values to the parent constructor (they are all 0 right now)
    public BatchWorkload(long id, int cpuCores, int memoryMb, int durationTicks, int releaseTick) {
        super(0, 0, 0, 0, 0);
    }

    // TODO Task 1: urgency = 100 + 2 x max(0, nowTick - releaseTick)
    //  - a negative nowTick -> throw IllegalArgumentException
    //  - must not overflow: a huge nowTick gives Integer.MAX_VALUE, never a negative number
    @Override
    public int urgencyAt(int nowTick) {
        throw new UnsupportedOperationException("TODO Task 1");
    }

    // TODO Task 1: a batch job has no deadline -> return Integer.MAX_VALUE
    @Override
    public int latestStartTick() {
        throw new UnsupportedOperationException("TODO Task 1");
    }
}
