package com.example.dashboard.dto;

import com.example.dashboard.model.AlertThreshold;
import com.example.dashboard.model.ResourceType;

import java.util.Map;

public class AlertConfigView {
    private Map<ResourceType, AlertThreshold> thresholds;
    private boolean browserNotificationEnabled;
    private int silentWindowMinutes;

    public AlertConfigView() {
    }

    public AlertConfigView(Map<ResourceType, AlertThreshold> thresholds, boolean browserNotificationEnabled, int silentWindowMinutes) {
        this.thresholds = thresholds;
        this.browserNotificationEnabled = browserNotificationEnabled;
        this.silentWindowMinutes = silentWindowMinutes;
    }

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
