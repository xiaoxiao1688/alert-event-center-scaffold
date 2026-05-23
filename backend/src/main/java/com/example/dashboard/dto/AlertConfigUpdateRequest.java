package com.example.dashboard.dto;

import com.example.dashboard.model.AlertThreshold;
import com.example.dashboard.model.ResourceType;

import java.util.Map;

public class AlertConfigUpdateRequest {
    private Map<ResourceType, AlertThreshold> thresholds;
    private boolean browserNotificationEnabled = true;
    private int silentWindowMinutes = 10;

    public Map<ResourceType, AlertThreshold> getThresholds() {
        return thresholds;
    }

    public void setThresholds(Map<ResourceType, AlertThreshold> thresholds) {
        this.thresholds = thresholds;
    }

    public boolean isBrowserNotificationEnabled() {
        return browserNotificationEnabled;
    }

    public void setBrowserNotificationEnabled(boolean browserNotificationEnabled) {
        this.browserNotificationEnabled = browserNotificationEnabled;
    }

    public int getSilentWindowMinutes() {
        return silentWindowMinutes;
    }

    public void setSilentWindowMinutes(int silentWindowMinutes) {
        this.silentWindowMinutes = silentWindowMinutes;
    }
}
