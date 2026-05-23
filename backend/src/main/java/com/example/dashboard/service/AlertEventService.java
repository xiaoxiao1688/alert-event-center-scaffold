package com.example.dashboard.service;

import com.example.dashboard.dto.AlertActionResponse;
import com.example.dashboard.dto.DashboardSummary;
import com.example.dashboard.model.AlertEvent;
import com.example.dashboard.model.AlertSeverity;
import com.example.dashboard.model.AlertThreshold;
import com.example.dashboard.model.ResourceType;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class AlertEventService {
    private final List<AlertEvent> events = new CopyOnWriteArrayList<>();

    public List<AlertEvent> listEvents() {
        ArrayList<AlertEvent> result = new ArrayList<>(events);
        result.sort(Comparator.comparing(AlertEvent::getLastTriggeredAt).reversed());
        return result;
    }

    public DashboardSummary summary() {
        long total = events.size();
        long open = events.stream().filter(e -> "OPEN".equals(e.getStatus())).count();
        long acked = events.stream().filter(e -> "ACKED".equals(e.getStatus())).count();
        long silenced = events.stream().filter(e -> "SILENCED".equals(e.getStatus())).count();
        AlertEvent latest = events.stream()
                .max(Comparator.comparing(AlertEvent::getLastTriggeredAt))
                .orElse(null);
        return new DashboardSummary(total, open, acked, silenced, latest);
    }

    public AlertEvent findById(String id) {
        return events.stream()
                .filter(event -> event.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public AlertEvent record(String host, ResourceType resourceType, AlertSeverity severity, double value, AlertThreshold threshold) {
        Instant now = Instant.now();
        AlertThreshold effective = threshold == null ? new AlertThreshold() : threshold;
        Duration mergeWindow = Duration.ofMinutes(Math.max(1, effective.getSilentWindowMinutes()));

        AlertEvent existing = events.stream()
                .filter(event -> event.getHost().equals(host))
                .filter(event -> event.getResourceType() == resourceType)
                .filter(event -> event.getSeverity() == severity)
                .filter(event -> Duration.between(event.getLastTriggeredAt(), now).compareTo(mergeWindow) <= 0)
                .findFirst()
                .orElse(null);

        if (existing != null) {
            existing.setValue(value);
            existing.setLastTriggeredAt(now);
            existing.setTriggerCount(existing.getTriggerCount() + 1);
            return existing;
        }

        AlertEvent event = new AlertEvent();
        event.setId(UUID.randomUUID().toString());
        event.setHost(host);
        event.setResourceType(resourceType);
        event.setSeverity(severity);
        event.setValue(value);
        event.setFirstTriggeredAt(now);
        event.setLastTriggeredAt(now);
        event.setTriggerCount(1);
        event.setStatus("OPEN");
        events.add(event);
        return event;
    }

    public AlertActionResponse acknowledge(String id) {
        AlertEvent event = findById(id);
        if (event == null) {
            return new AlertActionResponse(null, "NOT_FOUND");
        }
        event.setStatus("ACKED");
        return new AlertActionResponse(event, "ACKED");
    }

    public AlertActionResponse silence(String id, int minutes) {
        AlertEvent event = findById(id);
        if (event == null) {
            return new AlertActionResponse(null, "NOT_FOUND");
        }
        event.setStatus("SILENCED");
        event.setSilencedUntil(Instant.now().plus(Duration.ofMinutes(Math.max(1, minutes))));
        return new AlertActionResponse(event, "SILENCED");
    }
}
