package edu.practice.scheduler.model;

/**
 * A job that needs CPU cores and memory for a number of ticks.
 * GIVEN — do not change this class.
 */
public abstract class Workload {

    private final long id;
    private final int cpuCores;
    private final int memoryMb;
    private final int durationTicks;
    private final int releaseTick;

    protected Workload(long id, int cpuCores, int memoryMb, int durationTicks, int releaseTick) {
        this.id = id;
        this.cpuCores = cpuCores;
        this.memoryMb = memoryMb;
        this.durationTicks = durationTicks;
        this.releaseTick = releaseTick;
    }

    public long getId() { return id; }
    public int getCpuCores() { return cpuCores; }
    public int getMemoryMb() { return memoryMb; }
    public int getDurationTicks() { return durationTicks; }
    public int getReleaseTick() { return releaseTick; }

    /** How urgent this job is at nowTick. Higher = schedule first. */
    public abstract int urgencyAt(int nowTick);

    /** The last tick this job may start on and still meet its deadline. */
    public abstract int latestStartTick();
}
