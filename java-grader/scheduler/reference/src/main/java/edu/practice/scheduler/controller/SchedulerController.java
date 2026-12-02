package edu.practice.scheduler.controller;

import edu.practice.scheduler.service.*;
import edu.practice.scheduler.model.*;
import edu.practice.scheduler.dto.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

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

    // TASK 4 (4 marks): GET /api/workloads/{id}/urgency?nowTick=...
    @GetMapping("/{id}/urgency")
    public Map<String, Object> urgency(@PathVariable long id, @RequestParam int nowTick) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", id);
        result.put("nowTick", nowTick);
        result.put("urgency", service.urgency(id, nowTick));
        return result;
    }

    // TASK 4 (4 marks): GET /api/workloads/ranked?nowTick=...
    @GetMapping("/ranked")
    public List<Workload> ranked(@RequestParam int nowTick) {
        return service.ranked(nowTick);
    }

    // TASK 4 (4 marks): POST /api/workloads/preview
    @PostMapping("/preview")
    public SchedulePlan preview(@RequestBody PlanRequest request) {
        return service.preview(request);
    }

    // TASK 4 (4 marks): POST /api/workloads/commit
    @PostMapping("/commit")
    public SchedulePlan commit(@RequestBody CommitRequest request) {
        return service.commit(request);
    }

    // TASK 4 (4 marks): GET /api/workloads/reservations
    @GetMapping("/reservations")
    public List<Reservation> reservations() {
        return service.reservations();
    }
}
