package com.example.dashboard.model;

import java.time.Instant;
import java.util.List;

public class MaintenanceWindow {
    private String id;
    private String title;
    private String description;
    private Instant startTime;
    private Instant endTime;
    private String status;
    private List<ResourceType> scopes;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<ResourceType> getScopes() {
        return scopes;
    }

    public void setScopes(List<ResourceType> scopes) {
        this.scopes = scopes;
    }
}

