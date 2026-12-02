package edu.practice.scheduler.repo;

import edu.practice.scheduler.model.BatchWorkload;
import edu.practice.scheduler.model.Workload;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class WorkloadRepository {

    private final Map<Long, Workload> map = new ConcurrentHashMap<>();

    public WorkloadRepository() {
        //                            id cpu  memMb dur release
        map.put(1L, new BatchWorkload(1, 2, 4000, 3, 0));
        map.put(3L, new BatchWorkload(3, 2, 2000, 2, 1));

        // TODO Task 2: once DeadlineWorkload exists, seed the two deadline jobs:
        //   id 2: cpu 4, memory 6000, duration 2, release 0, deadline 4
        //   id 4: cpu 3, memory 6000, duration 3, release 1, deadline 6
    }

    public Collection<Workload> all() {
        return List.copyOf(map.values());
    }

    /** Returns the workload, or null if the id does not exist. */
    public Workload find(long id) {
        return map.get(id);
    }
}
