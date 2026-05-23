package com.example.dashboard.service;

import com.example.dashboard.dto.MaintenanceSummary;
import com.example.dashboard.dto.MaintenanceWindowRequest;
import com.example.dashboard.model.MaintenanceWindow;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class MaintenanceWindowService {
    private final List<MaintenanceWindow> windows = new CopyOnWriteArrayList<>();

    public List<MaintenanceWindow> list() {
        ArrayList<MaintenanceWindow> result = new ArrayList<>(windows);
        result.sort(Comparator.comparing(MaintenanceWindow::getStartTime, Comparator.nullsLast(Comparator.naturalOrder())));
        return result;
    }

    public MaintenanceWindow create(MaintenanceWindowRequest request) {
        MaintenanceWindow window = new MaintenanceWindow();
        window.setId(UUID.randomUUID().toString());
        window.setTitle(request.getTitle());
        window.setDescription(request.getDescription());
        window.setStartTime(request.getStartTime());
        window.setEndTime(request.getEndTime());
        window.setScopes(request.getScopes());
        window.setStatus(resolveStatus(request.getStartTime(), request.getEndTime()));
        windows.add(window);
        return window;
    }

    public MaintenanceSummary summary() {
        long total = windows.size();
        long scheduled = windows.stream().filter(w -> "SCHEDULED".equals(w.getStatus())).count();
        long active = windows.stream().filter(w -> "ACTIVE".equals(w.getStatus())).count();
        return new MaintenanceSummary(total, scheduled, active);
    }

    private String resolveStatus(Instant start, Instant end) {
        Instant now = Instant.now();
        if (start != null && end != null && !now.isBefore(start) && now.isBefore(end)) {
            return "ACTIVE";
        }
        return "SCHEDULED";
    }
}

