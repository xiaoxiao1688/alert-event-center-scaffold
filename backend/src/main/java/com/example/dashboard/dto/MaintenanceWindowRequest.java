package com.example.dashboard.dto;

import com.example.dashboard.model.ResourceType;

import java.time.Instant;
import java.util.List;

public class MaintenanceWindowRequest {
    private String title;
    private String description;
    private Instant startTime;
    private Instant endTime;
    private List<ResourceType> scopes;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public List<ResourceType> getScopes() {
        return scopes;
    }

    public void setScopes(List<ResourceType> scopes) {
        this.scopes = scopes;
    }
}

