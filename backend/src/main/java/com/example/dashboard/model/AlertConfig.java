package com.example.dashboard.model;

import java.util.EnumMap;
import java.util.Map;

public class AlertConfig {
    private Map<ResourceType, AlertThreshold> thresholds = new EnumMap<>(ResourceType.class);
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
