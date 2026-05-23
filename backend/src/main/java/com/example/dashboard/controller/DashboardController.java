package com.example.dashboard.controller;

import com.example.dashboard.dto.DashboardSummary;
import com.example.dashboard.service.AlertEventService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final AlertEventService eventService;

    public DashboardController(AlertEventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/summary")
    public DashboardSummary summary() {
        return eventService.summary();
    }
}

