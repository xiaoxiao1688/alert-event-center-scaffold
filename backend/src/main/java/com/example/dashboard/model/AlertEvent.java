package com.example.dashboard.model;

import java.time.Instant;

public class AlertEvent {
    private String id;
    private String host;
    private ResourceType resourceType;
    private AlertSeverity severity;
    private double value;
    private Instant firstTriggeredAt;
    private Instant lastTriggeredAt;
    private int triggerCount;
    private String status;
    private Instant silencedUntil;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public ResourceType getResourceType() {
        return resourceType;
    }

    public void setResourceType(ResourceType resourceType) {
        this.resourceType = resourceType;
    }

    public AlertSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(AlertSeverity severity) {
        this.severity = severity;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public Instant getFirstTriggeredAt() {
        return firstTriggeredAt;
    }

    public void setFirstTriggeredAt(Instant firstTriggeredAt) {
        this.firstTriggeredAt = firstTriggeredAt;
    }

    public Instant getLastTriggeredAt() {
        return lastTriggeredAt;
    }

    public void setLastTriggeredAt(Instant lastTriggeredAt) {
        this.lastTriggeredAt = lastTriggeredAt;
    }

    public int getTriggerCount() {
        return triggerCount;
    }

    public void setTriggerCount(int triggerCount) {
        this.triggerCount = triggerCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getSilencedUntil() {
        return silencedUntil;
    }

    public void setSilencedUntil(Instant silencedUntil) {
        this.silencedUntil = silencedUntil;
    }
}

