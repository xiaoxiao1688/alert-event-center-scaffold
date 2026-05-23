package com.example.dashboard.dto;

import com.example.dashboard.model.AlertEvent;

public class AlertActionResponse {
    private final AlertEvent event;
    private final String action;

    public AlertActionResponse(AlertEvent event, String action) {
        this.event = event;
        this.action = action;
    }

    public AlertEvent getEvent() {
        return event;
    }

    public String getAction() {
        return action;
    }
}

