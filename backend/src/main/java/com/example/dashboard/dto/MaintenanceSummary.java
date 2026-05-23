package com.example.dashboard.dto;

public class MaintenanceSummary {
    private final long totalWindows;
    private final long scheduledWindows;
    private final long activeWindows;

    public MaintenanceSummary(long totalWindows, long scheduledWindows, long activeWindows) {
        this.totalWindows = totalWindows;
        this.scheduledWindows = scheduledWindows;
        this.activeWindows = activeWindows;
    }

    public long getTotalWindows() {
        return totalWindows;
    }

    public long getScheduledWindows() {
        return scheduledWindows;
    }

    public long getActiveWindows() {
        return activeWindows;
    }
}

