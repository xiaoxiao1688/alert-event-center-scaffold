package com.example.dashboard.service;

import com.example.dashboard.dto.AlertConfigUpdateRequest;
import com.example.dashboard.dto.AlertConfigView;
import com.example.dashboard.model.AlertThreshold;
import com.example.dashboard.model.ResourceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AlertConfigServiceTest {

    @TempDir
    Path tempDir;

    private AlertConfigService service;

    @BeforeEach
    void setUp() throws Exception {
        service = new AlertConfigService();
        Path configPath = tempDir.resolve("alert-config.json");
        Field field = AlertConfigService.class.getDeclaredField("configPath");
        field.setAccessible(true);
        field.set(service, configPath);
        service.init();
    }

    // --- Defaults ---

    @Test
    void initCreatesDefaultConfig() {
        AlertConfigView view = service.getView();

        assertThat(view.getThresholds()).containsKey(ResourceType.CPU);
        assertThat(view.getThresholds()).containsKey(ResourceType.MEMORY);
        assertThat(view.getThresholds()).containsKey(ResourceType.STORAGE);
        assertThat(view.getThresholds().get(ResourceType.CPU).getWarning()).isEqualTo(70);
        assertThat(view.getThresholds().get(ResourceType.CPU).getCritical()).isEqualTo(90);
        assertThat(view.getSilentWindowMinutes()).isEqualTo(10);
    }

    @Test
    void configFileIsCreatedOnInit() {
        Path configFile = tempDir.resolve("alert-config.json");
        assertThat(Files.exists(configFile)).isTrue();
    }

    // --- Update and persistence ---

    @Test
    void updateConfigPersistsToFile() throws IOException {
        AlertConfigUpdateRequest request = buildRequest(60, 85, 65, 88, 70, 90, 5, false);

        service.updateConfig(request);

        AlertConfigView view = service.getView();
        assertThat(view.getThresholds().get(ResourceType.CPU).getWarning()).isEqualTo(60);
        assertThat(view.getThresholds().get(ResourceType.CPU).getCritical()).isEqualTo(85);
        assertThat(view.getSilentWindowMinutes()).isEqualTo(5);
        assertThat(view.isBrowserNotificationEnabled()).isFalse();
    }

    @Test
    void configSurvivesReload() throws Exception {
        AlertConfigUpdateRequest request = buildRequest(55, 80, 65, 88, 70, 90, 15, true);
        service.updateConfig(request);

        AlertConfigService reloaded = new AlertConfigService();
        Field field = AlertConfigService.class.getDeclaredField("configPath");
        field.setAccessible(true);
        field.set(reloaded, tempDir.resolve("alert-config.json"));
        reloaded.init();

        AlertConfigView view = reloaded.getView();
        assertThat(view.getThresholds().get(ResourceType.CPU).getWarning()).isEqualTo(55);
        assertThat(view.getThresholds().get(ResourceType.CPU).getCritical()).isEqualTo(80);
        assertThat(view.getSilentWindowMinutes()).isEqualTo(15);
    }

    @Test
    void globalSilentWindowIsIndependentOfThresholds() throws Exception {
        AlertConfigUpdateRequest request = buildRequest(70, 90, 75, 92, 80, 95, 20, true);
        service.updateConfig(request);

        AlertConfigService reloaded = new AlertConfigService();
        Field field = AlertConfigService.class.getDeclaredField("configPath");
        field.setAccessible(true);
        field.set(reloaded, tempDir.resolve("alert-config.json"));
        reloaded.init();

        assertThat(reloaded.getConfig().getSilentWindowMinutes()).isEqualTo(20);
    }

    // --- Validation ---

    @Test
    void rejectsWarningGreaterThanOrEqualCritical() {
        AlertConfigUpdateRequest request = buildRequest(90, 70, 75, 92, 80, 95, 10, true);

        assertThatThrownBy(() -> service.updateConfig(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("warning must be less than critical");
    }

    @Test
    void rejectsWarningEqualToCritical() {
        AlertConfigUpdateRequest request = buildRequest(80, 80, 75, 92, 80, 95, 10, true);

        assertThatThrownBy(() -> service.updateConfig(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("warning must be less than critical");
    }

    @Test
    void rejectsNegativeThreshold() {
        AlertConfigUpdateRequest request = buildRequest(-5, 90, 75, 92, 80, 95, 10, true);

        assertThatThrownBy(() -> service.updateConfig(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must be between 0 and 100");
    }

    @Test
    void rejectsThresholdAbove100() {
        AlertConfigUpdateRequest request = buildRequest(70, 110, 75, 92, 80, 95, 10, true);

        assertThatThrownBy(() -> service.updateConfig(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must be between 0 and 100");
    }

    @Test
    void rejectsSilentWindowBelowOne() {
        AlertConfigUpdateRequest request = buildRequest(70, 90, 75, 92, 80, 95, 0, true);

        assertThatThrownBy(() -> service.updateConfig(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Silent window must be at least 1");
    }

    @Test
    void rejectsEmptyThresholds() {
        AlertConfigUpdateRequest request = new AlertConfigUpdateRequest();
        request.setThresholds(new EnumMap<>(ResourceType.class));
        request.setSilentWindowMinutes(10);

        assertThatThrownBy(() -> service.updateConfig(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be empty");
    }

    @Test
    void validConfigIsAccepted() throws IOException {
        AlertConfigUpdateRequest request = buildRequest(50, 80, 60, 85, 70, 90, 5, false);

        service.updateConfig(request);

        AlertConfigView view = service.getView();
        assertThat(view.getThresholds().get(ResourceType.CPU).getWarning()).isEqualTo(50);
    }

    // --- Helper ---

    private AlertConfigUpdateRequest buildRequest(
            double cpuWarn, double cpuCrit,
            double memWarn, double memCrit,
            double storWarn, double storCrit,
            int silentWindow, boolean browserNotify) {
        AlertConfigUpdateRequest request = new AlertConfigUpdateRequest();
        Map<ResourceType, AlertThreshold> thresholds = new EnumMap<>(ResourceType.class);
        AlertThreshold cpu = new AlertThreshold();
        cpu.setWarning(cpuWarn);
        cpu.setCritical(cpuCrit);
        thresholds.put(ResourceType.CPU, cpu);
        AlertThreshold mem = new AlertThreshold();
        mem.setWarning(memWarn);
        mem.setCritical(memCrit);
        thresholds.put(ResourceType.MEMORY, mem);
        AlertThreshold stor = new AlertThreshold();
        stor.setWarning(storWarn);
        stor.setCritical(storCrit);
        thresholds.put(ResourceType.STORAGE, stor);
        request.setThresholds(thresholds);
        request.setSilentWindowMinutes(silentWindow);
        request.setBrowserNotificationEnabled(browserNotify);
        return request;
    }
}
