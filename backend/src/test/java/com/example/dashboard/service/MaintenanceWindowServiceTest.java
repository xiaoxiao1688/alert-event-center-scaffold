package com.example.dashboard.service;

import com.example.dashboard.dto.MaintenanceSummary;
import com.example.dashboard.dto.MaintenanceWindowRequest;
import com.example.dashboard.model.ResourceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MaintenanceWindowServiceTest {
    private MaintenanceWindowService service;

    @BeforeEach
    void setUp() {
        service = new MaintenanceWindowService();
    }

    @Test
    void createsScheduledWindow() {
        MaintenanceWindowRequest request = new MaintenanceWindowRequest();
        request.setTitle("Database patch");
        request.setDescription("planned reboot");
        request.setStartTime(Instant.now().plusSeconds(3600));
        request.setEndTime(Instant.now().plusSeconds(7200));
        request.setScopes(List.of(ResourceType.CPU, ResourceType.MEMORY));

        var created = service.create(request);

        assertThat(created.getId()).isNotBlank();
        assertThat(created.getStatus()).isEqualTo("SCHEDULED");
    }

    @Test
    void summaryCountsScheduledAndActive() {
        MaintenanceWindowRequest active = new MaintenanceWindowRequest();
        active.setTitle("Active");
        active.setStartTime(Instant.now().minusSeconds(60));
        active.setEndTime(Instant.now().plusSeconds(600));
        service.create(active);

        MaintenanceWindowRequest scheduled = new MaintenanceWindowRequest();
        scheduled.setTitle("Scheduled");
        scheduled.setStartTime(Instant.now().plusSeconds(3600));
        scheduled.setEndTime(Instant.now().plusSeconds(7200));
        service.create(scheduled);

        MaintenanceSummary summary = service.summary();
        assertThat(summary.getTotalWindows()).isEqualTo(2);
        assertThat(summary.getActiveWindows()).isEqualTo(1);
        assertThat(summary.getScheduledWindows()).isEqualTo(1);
    }
}

