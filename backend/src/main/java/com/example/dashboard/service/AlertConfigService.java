package com.example.dashboard.service;

import com.example.dashboard.dto.AlertConfigUpdateRequest;
import com.example.dashboard.dto.AlertConfigView;
import com.example.dashboard.model.AlertConfig;
import com.example.dashboard.model.AlertThreshold;
import com.example.dashboard.model.ResourceType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class AlertConfigService {
    private final ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules()
            .enable(SerializationFeature.INDENT_OUTPUT);
    private Path configPath = Path.of("data", "alert-config.json");

    private AlertConfig config;

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(configPath.getParent());
        this.config = loadOrCreateDefault();
    }

    public synchronized AlertConfig getConfig() {
        return config;
    }

    public synchronized AlertConfigView getView() {
        return new AlertConfigView(config.getThresholds(), config.isBrowserNotificationEnabled(), config.getSilentWindowMinutes());
    }

    public synchronized AlertConfigView updateConfig(AlertConfigUpdateRequest request) throws IOException {
        validate(request);
        AlertConfig next = new AlertConfig();
        next.setThresholds(request.getThresholds());
        next.setBrowserNotificationEnabled(request.isBrowserNotificationEnabled());
        next.setSilentWindowMinutes(request.getSilentWindowMinutes());
        this.config = next;
        objectMapper.writeValue(configPath.toFile(), next);
        return getView();
    }

    private void validate(AlertConfigUpdateRequest request) {
        if (request.getThresholds() == null || request.getThresholds().isEmpty()) {
            throw new IllegalArgumentException("Thresholds must not be empty");
        }
        if (request.getSilentWindowMinutes() < 1) {
            throw new IllegalArgumentException("Silent window must be at least 1 minute");
        }
        for (var entry : request.getThresholds().entrySet()) {
            AlertThreshold t = entry.getValue();
            if (t == null) {
                throw new IllegalArgumentException("Threshold for " + entry.getKey() + " must not be null");
            }
            if (t.getWarning() < 0 || t.getWarning() > 100) {
                throw new IllegalArgumentException(entry.getKey() + " warning must be between 0 and 100");
            }
            if (t.getCritical() < 0 || t.getCritical() > 100) {
                throw new IllegalArgumentException(entry.getKey() + " critical must be between 0 and 100");
            }
            if (t.getWarning() >= t.getCritical()) {
                throw new IllegalArgumentException(entry.getKey() + " warning must be less than critical");
            }
        }
    }

    private AlertConfig loadOrCreateDefault() throws IOException {
        if (Files.exists(configPath)) {
            return objectMapper.readValue(configPath.toFile(), AlertConfig.class);
        }
        AlertConfig defaultConfig = new AlertConfig();
        defaultConfig.getThresholds().put(ResourceType.CPU, threshold(70, 90));
        defaultConfig.getThresholds().put(ResourceType.MEMORY, threshold(75, 92));
        defaultConfig.getThresholds().put(ResourceType.STORAGE, threshold(80, 95));
        defaultConfig.setSilentWindowMinutes(10);
        objectMapper.writeValue(configPath.toFile(), defaultConfig);
        return defaultConfig;
    }

    private AlertThreshold threshold(double warning, double critical) {
        AlertThreshold threshold = new AlertThreshold();
        threshold.setWarning(warning);
        threshold.setCritical(critical);
        return threshold;
    }
}
