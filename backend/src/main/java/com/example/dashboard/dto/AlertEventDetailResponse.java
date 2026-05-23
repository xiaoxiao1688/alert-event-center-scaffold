package com.example.dashboard.dto;

import com.example.dashboard.model.AlertEvent;

public class AlertEventDetailResponse {
    private final AlertEvent event;
    private final boolean browserNotificationAllowed;

    public AlertEventDetailResponse(AlertEvent event, boolean browserNotificationAllowed) {
        this.event = event;
        this.browserNotificationAllowed = browserNotificationAllowed;
    }

    public AlertEvent getEvent() {
        return event;
    }

    public boolean isBrowserNotificationAllowed() {
        return browserNotificationAllowed;
    }
}

