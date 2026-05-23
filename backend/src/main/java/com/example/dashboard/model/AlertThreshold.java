package com.example.dashboard.model;

public class AlertThreshold {
    private double warning;
    private double critical;
    private boolean browserNotificationEnabled = true;
    private int silentWindowMinutes = 10;

    public double getWarning() {
        return warning;
    }

    public void setWarning(double warning) {
        this.warning = warning;
    }

    public double getCritical() {
        return critical;
    }

    public void setCritical(double critical) {
        this.critical = critical;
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

