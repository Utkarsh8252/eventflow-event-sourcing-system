package com.eventflow.controller;

import com.eventflow.service.AnalyticsService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final AnalyticsService service;
    public AnalyticsController(AnalyticsService service) { this.service=service; }
    @GetMapping("/orders/by-status") public Map<String, Long> counts() { return service.countsByStatus(); }
}
