package com.example.dashboard.service;

import com.example.dashboard.model.AlertEvent;
import com.example.dashboard.model.AlertSeverity;
import com.example.dashboard.model.AlertThreshold;
import com.example.dashboard.model.ResourceType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AlertEventServiceTest {
    @Test
    void mergesEventsInsideSilentWindow() {
        AlertEventService service = new AlertEventService();
        AlertThreshold threshold = new AlertThreshold();
        threshold.setSilentWindowMinutes(15);

        AlertEvent first = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, threshold);
        AlertEvent second = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 84, threshold);

        assertThat(service.listEvents()).hasSize(1);
        assertThat(second.getId()).isEqualTo(first.getId());
        assertThat(second.getTriggerCount()).isEqualTo(2);
    }
}

