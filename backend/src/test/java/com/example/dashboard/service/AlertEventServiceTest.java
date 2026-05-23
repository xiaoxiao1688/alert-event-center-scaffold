package com.example.dashboard.service;

import com.example.dashboard.dto.AlertActionResponse;
import com.example.dashboard.dto.DashboardSummary;
import com.example.dashboard.model.AlertEvent;
import com.example.dashboard.model.AlertSeverity;
import com.example.dashboard.model.ResourceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class AlertEventServiceTest {

    private AlertEventService service;
    private static final int WINDOW = 10;

    @BeforeEach
    void setUp() {
        service = new AlertEventService();
    }

    // --- Merge logic ---

    @Test
    void mergesEventsInsideSilentWindow() {
        AlertEvent first = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        AlertEvent second = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 84, WINDOW);

        assertThat(service.listEvents()).hasSize(1);
        assertThat(second.getId()).isEqualTo(first.getId());
        assertThat(second.getTriggerCount()).isEqualTo(2);
        assertThat(second.getValue()).isEqualTo(84);
    }

    @Test
    void doesNotMergeDifferentHosts() {
        service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        service.record("node-b", ResourceType.CPU, AlertSeverity.WARNING, 84, WINDOW);

        assertThat(service.listEvents()).hasSize(2);
    }

    @Test
    void doesNotMergeDifferentResourceTypes() {
        service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        service.record("node-a", ResourceType.MEMORY, AlertSeverity.WARNING, 84, WINDOW);

        assertThat(service.listEvents()).hasSize(2);
    }

    @Test
    void doesNotMergeDifferentSeverities() {
        service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        service.record("node-a", ResourceType.CPU, AlertSeverity.CRITICAL, 95, WINDOW);

        assertThat(service.listEvents()).hasSize(2);
    }

    @Test
    void doesNotMergeOutsideSilentWindow() {
        AlertEvent first = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        first.setLastTriggeredAt(Instant.now().minus(Duration.ofMinutes(11)));

        service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 84, WINDOW);

        assertThat(service.listEvents()).hasSize(2);
    }

    @Test
    void doesNotMergeIntoActivelySilencedEvent() {
        AlertEvent first = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        service.silence(first.getId(), 10);

        AlertEvent second = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 84, WINDOW);

        assertThat(service.listEvents()).hasSize(2);
        assertThat(second.getId()).isNotEqualTo(first.getId());
    }

    @Test
    void mergesIntoExpiredSilencedEvent() {
        AlertEvent first = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        first.setStatus("SILENCED");
        first.setSilencedUntil(Instant.now().minus(Duration.ofMinutes(1)));

        AlertEvent second = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 84, WINDOW);

        assertThat(service.listEvents()).hasSize(1);
        assertThat(second.getId()).isEqualTo(first.getId());
        assertThat(second.getTriggerCount()).isEqualTo(2);
    }

    @Test
    void mergePicksMostRecentMatchingEvent() {
        AlertEvent older = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 70, WINDOW);
        older.setLastTriggeredAt(Instant.now().minus(Duration.ofMinutes(5)));

        AlertEvent newer = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 80, WINDOW);

        AlertEvent third = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 85, WINDOW);

        assertThat(third.getId()).isEqualTo(newer.getId());
        assertThat(older.getTriggerCount()).isEqualTo(1);
        assertThat(newer.getTriggerCount()).isEqualTo(3);
    }

    @Test
    void mergePreservesFirstTriggeredAt() {
        AlertEvent first = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        Instant firstTriggered = first.getFirstTriggeredAt();

        service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 84, WINDOW);

        assertThat(first.getFirstTriggeredAt()).isEqualTo(firstTriggered);
        assertThat(first.getLastTriggeredAt()).isAfterOrEqualTo(firstTriggered);
    }

    @Test
    void windowOfZeroDefaultsToOneMinute() {
        AlertEvent first = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, 0);
        AlertEvent second = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 84, 0);

        assertThat(service.listEvents()).hasSize(1);
        assertThat(second.getId()).isEqualTo(first.getId());
    }

    // --- Status transitions on merge ---

    @Test
    void mergeResetsAckedStatusToOpen() {
        AlertEvent event = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        service.acknowledge(event.getId());
        assertThat(event.getStatus()).isEqualTo("ACKED");

        AlertEvent merged = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 88, WINDOW);

        assertThat(merged.getId()).isEqualTo(event.getId());
        assertThat(merged.getStatus()).isEqualTo("OPEN");
        assertThat(merged.getTriggerCount()).isEqualTo(2);
    }

    @Test
    void mergeResetsExpiredSilencedToOpen() {
        AlertEvent event = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        event.setStatus("SILENCED");
        event.setSilencedUntil(Instant.now().minus(Duration.ofMinutes(1)));

        AlertEvent merged = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 88, WINDOW);

        assertThat(merged.getId()).isEqualTo(event.getId());
        assertThat(merged.getStatus()).isEqualTo("OPEN");
        assertThat(merged.getSilencedUntil()).isNull();
    }

    @Test
    void mergeClearsSilencedUntilField() {
        AlertEvent event = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        service.acknowledge(event.getId());

        service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 88, WINDOW);

        assertThat(event.getSilencedUntil()).isNull();
    }

    // --- Silence expiry on list/summary ---

    @Test
    void listEventsAutoExpiresOldSilence() {
        AlertEvent event = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        event.setStatus("SILENCED");
        event.setSilencedUntil(Instant.now().minus(Duration.ofSeconds(1)));

        var list = service.listEvents();

        assertThat(list.get(0).getStatus()).isEqualTo("OPEN");
        assertThat(list.get(0).getSilencedUntil()).isNull();
    }

    @Test
    void summaryAutoExpiresOldSilence() {
        AlertEvent event = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        event.setStatus("SILENCED");
        event.setSilencedUntil(Instant.now().minus(Duration.ofSeconds(1)));

        DashboardSummary summary = service.summary();

        assertThat(summary.getSilencedAlerts()).isEqualTo(0);
        assertThat(summary.getOpenAlerts()).isEqualTo(1);
    }

    @Test
    void activeSilenceNotExpired() {
        AlertEvent event = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        service.silence(event.getId(), 10);

        DashboardSummary summary = service.summary();

        assertThat(summary.getSilencedAlerts()).isEqualTo(1);
        assertThat(summary.getOpenAlerts()).isEqualTo(0);
    }

    // --- Ack / Silence actions ---

    @Test
    void acknowledgeUpdatesStatus() {
        AlertEvent event = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        AlertActionResponse response = service.acknowledge(event.getId());

        assertThat(response.getAction()).isEqualTo("ACKED");
        assertThat(event.getStatus()).isEqualTo("ACKED");
    }

    @Test
    void acknowledgeReturnsNotFoundForBadId() {
        AlertActionResponse response = service.acknowledge("nonexistent");
        assertThat(response.getAction()).isEqualTo("NOT_FOUND");
        assertThat(response.getEvent()).isNull();
    }

    @Test
    void silenceUpdatesStatusAndSetsExpiry() {
        AlertEvent event = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        AlertActionResponse response = service.silence(event.getId(), 10);

        assertThat(response.getAction()).isEqualTo("SILENCED");
        assertThat(event.getStatus()).isEqualTo("SILENCED");
        assertThat(event.getSilencedUntil()).isAfter(Instant.now());
        assertThat(event.getSilencedUntil()).isBefore(Instant.now().plus(Duration.ofMinutes(11)));
    }

    @Test
    void silenceUsesProvidedMinutes() {
        AlertEvent event = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        service.silence(event.getId(), 30);

        assertThat(event.getSilencedUntil()).isAfter(Instant.now().plus(Duration.ofMinutes(29)));
        assertThat(event.getSilencedUntil()).isBefore(Instant.now().plus(Duration.ofMinutes(31)));
    }

    // --- Summary consistency ---

    @Test
    void summaryCountsCorrectly() {
        service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        AlertEvent acked = service.record("node-b", ResourceType.MEMORY, AlertSeverity.CRITICAL, 95, WINDOW);
        service.acknowledge(acked.getId());
        AlertEvent silenced = service.record("node-c", ResourceType.STORAGE, AlertSeverity.WARNING, 85, WINDOW);
        service.silence(silenced.getId(), 10);

        DashboardSummary summary = service.summary();

        assertThat(summary.getTotalAlerts()).isEqualTo(3);
        assertThat(summary.getOpenAlerts()).isEqualTo(1);
        assertThat(summary.getAckedAlerts()).isEqualTo(1);
        assertThat(summary.getSilencedAlerts()).isEqualTo(1);
        assertThat(summary.getLatestAlert()).isNotNull();
    }

    @Test
    void summaryUpdatesAfterMergeResetsAcked() {
        AlertEvent event = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        service.acknowledge(event.getId());

        DashboardSummary before = service.summary();
        assertThat(before.getAckedAlerts()).isEqualTo(1);
        assertThat(before.getOpenAlerts()).isEqualTo(0);

        service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 88, WINDOW);

        DashboardSummary after = service.summary();
        assertThat(after.getAckedAlerts()).isEqualTo(0);
        assertThat(after.getOpenAlerts()).isEqualTo(1);
    }

    @Test
    void listReturnsSortedByLastTriggered() {
        AlertEvent first = service.record("node-a", ResourceType.CPU, AlertSeverity.WARNING, 82, WINDOW);
        AlertEvent second = service.record("node-b", ResourceType.MEMORY, AlertSeverity.WARNING, 78, WINDOW);
        first.setLastTriggeredAt(Instant.now().minus(Duration.ofMinutes(5)));

        var list = service.listEvents();
        assertThat(list.get(0).getId()).isEqualTo(second.getId());
        assertThat(list.get(1).getId()).isEqualTo(first.getId());
    }
}
