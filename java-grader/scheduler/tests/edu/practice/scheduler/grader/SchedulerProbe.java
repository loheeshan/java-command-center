package edu.practice.scheduler.grader;

import edu.practice.scheduler.model.Workload;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/** Reflection helpers: DeadlineWorkload is created by the student, so the suite must compile without it. */
final class SchedulerProbe {
    private SchedulerProbe() {}

    static final String DEADLINE = "edu.practice.scheduler.model.DeadlineWorkload";

    static Class<?> deadlineClass() {
        try {
            return Class.forName(DEADLINE);
        } catch (ClassNotFoundException e) {
            throw new AssertionError("DeadlineWorkload not found: create " + DEADLINE);
        }
    }

    static Workload deadline(long id, int cpu, int mem, int duration, int release, int deadlineTick) {
        Class<?> c = deadlineClass();
        try {
            Constructor<?> k = c.getConstructor(long.class, int.class, int.class, int.class, int.class, int.class);
            Object o = k.newInstance(id, cpu, mem, duration, release, deadlineTick);
            if (!(o instanceof Workload w)) throw new AssertionError("DeadlineWorkload must extend Workload");
            return w;
        } catch (NoSuchMethodException e) {
            throw new AssertionError("DeadlineWorkload needs a public constructor (long id, int cpuCores, int memoryMb, int durationTicks, int releaseTick, int deadlineTick)");
        } catch (InvocationTargetException e) {
            throw new AssertionError("DeadlineWorkload constructor threw " + e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Could not create DeadlineWorkload: " + e);
        }
    }

    static Object call(Object target, String name) {
        try {
            Method m = target.getClass().getMethod(name);
            return m.invoke(target);
        } catch (NoSuchMethodException e) {
            throw new AssertionError("Expected a public method " + name + "() on " + target.getClass().getSimpleName());
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException re) throw re;
            throw new AssertionError(e.getCause());
        } catch (IllegalAccessException e) {
            throw new AssertionError(name + " is not public");
        }
    }
}
