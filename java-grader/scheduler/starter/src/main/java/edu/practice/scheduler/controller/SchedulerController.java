package edu.practice.scheduler.controller;

import edu.practice.scheduler.model.Workload;
import edu.practice.scheduler.service.SchedulerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

@RestController
@RequestMapping("/api/workloads")
public class SchedulerController {

    private final SchedulerService service;

    public SchedulerController(SchedulerService service) {
        this.service = service;
    }

    @GetMapping
    public Collection<Workload> all() {
        return service.all();
    }

    // TODO Task 4: add these endpoints (no try/catch — let ApiExceptionHandler map errors):
    //
    //  GET  /api/workloads/{id}/urgency?nowTick=3
    //       -> 200 {"id": 2, "nowTick": 3, "urgency": 1000}   (use a LinkedHashMap)
    //  GET  /api/workloads/ranked?nowTick=0      -> 200 List<Workload>
    //  POST /api/workloads/preview  body PlanRequest   -> 200 SchedulePlan
    //  POST /api/workloads/commit   body CommitRequest -> 200 SchedulePlan
    //  GET  /api/workloads/reservations          -> 200 List<Reservation>
}
