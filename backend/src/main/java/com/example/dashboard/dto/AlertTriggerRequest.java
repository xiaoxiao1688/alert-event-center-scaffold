package com.example.dashboard.dto;

import com.example.dashboard.model.AlertSeverity;
import com.example.dashboard.model.ResourceType;

public class AlertTriggerRequest {
    private String host;
    private ResourceType resourceType;
    private AlertSeverity severity;
    private double value;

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
}

