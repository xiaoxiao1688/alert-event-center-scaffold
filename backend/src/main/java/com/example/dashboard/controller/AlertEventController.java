package com.example.dashboard.controller;

import com.example.dashboard.dto.AlertActionResponse;
import com.example.dashboard.dto.AlertTriggerRequest;
import com.example.dashboard.model.AlertEvent;
import com.example.dashboard.service.AlertConfigService;
import com.example.dashboard.service.AlertEventService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alert-events")
public class AlertEventController {
    private final AlertEventService eventService;
    private final AlertConfigService configService;

    public AlertEventController(AlertEventService eventService, AlertConfigService configService) {
        this.eventService = eventService;
        this.configService = configService;
    }

    @GetMapping
    public List<AlertEvent> list() {
        return eventService.listEvents();
    }

    @PostMapping("/sample")
    public AlertEvent createSample(@RequestBody AlertTriggerRequest request) {
        int silentWindow = configService.getConfig().getSilentWindowMinutes();
        return eventService.record(
                request.getHost(),
                request.getResourceType(),
                request.getSeverity(),
                request.getValue(),
                silentWindow);
    }

    @PostMapping("/{id}/ack")
    public AlertActionResponse acknowledge(@PathVariable String id) {
        return eventService.acknowledge(id);
    }

    @PostMapping("/{id}/silence")
    public AlertActionResponse silence(@PathVariable String id) {
        int silentWindow = configService.getConfig().getSilentWindowMinutes();
        return eventService.silence(id, silentWindow);
    }
}
