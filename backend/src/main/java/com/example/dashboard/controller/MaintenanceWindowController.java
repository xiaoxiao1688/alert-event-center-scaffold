package com.example.dashboard.controller;

import com.example.dashboard.dto.MaintenanceSummary;
import com.example.dashboard.dto.MaintenanceWindowRequest;
import com.example.dashboard.model.MaintenanceWindow;
import com.example.dashboard.service.MaintenanceWindowService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance-windows")
public class MaintenanceWindowController {
    private final MaintenanceWindowService service;

    public MaintenanceWindowController(MaintenanceWindowService service) {
        this.service = service;
    }

    @GetMapping
    public List<MaintenanceWindow> list() {
        return service.list();
    }

    @GetMapping("/summary")
    public MaintenanceSummary summary() {
        return service.summary();
    }

    @PostMapping
    public MaintenanceWindow create(@RequestBody MaintenanceWindowRequest request) {
        return service.create(request);
    }
}

