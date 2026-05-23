package com.example.dashboard.dto;

import com.example.dashboard.model.AlertEvent;

public class DashboardSummary {
    private final long totalAlerts;
    private final long openAlerts;
    private final long ackedAlerts;
    private final long silencedAlerts;
    private final AlertEvent latestAlert;

    public DashboardSummary(long totalAlerts, long openAlerts, long ackedAlerts, long silencedAlerts, AlertEvent latestAlert) {
        this.totalAlerts = totalAlerts;
        this.openAlerts = openAlerts;
        this.ackedAlerts = ackedAlerts;
        this.silencedAlerts = silencedAlerts;
        this.latestAlert = latestAlert;
    }

    public long getTotalAlerts() {
        return totalAlerts;
    }

    public long getOpenAlerts() {
        return openAlerts;
    }

    public long getAckedAlerts() {
        return ackedAlerts;
    }

    public long getSilencedAlerts() {
        return silencedAlerts;
    }

    public AlertEvent getLatestAlert() {
        return latestAlert;
    }
}

