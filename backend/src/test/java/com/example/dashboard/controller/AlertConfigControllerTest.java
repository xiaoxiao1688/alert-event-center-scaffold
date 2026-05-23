package com.example.dashboard.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AlertConfigControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void invalidConfigReturns400() throws Exception {
        Map<String, Object> payload = Map.of(
                "thresholds", Map.of(
                        "CPU", Map.of("warning", 95, "critical", 80)
                ),
                "silentWindowMinutes", 10,
                "browserNotificationEnabled", true
        );

        mockMvc.perform(put("/api/alert-config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void validConfigReturns200() throws Exception {
        Map<String, Object> payload = Map.of(
                "thresholds", Map.of(
                        "CPU", Map.of("warning", 70, "critical", 90),
                        "MEMORY", Map.of("warning", 75, "critical", 92),
                        "STORAGE", Map.of("warning", 80, "critical", 95)
                ),
                "silentWindowMinutes", 10,
                "browserNotificationEnabled", true
        );

        mockMvc.perform(put("/api/alert-config")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thresholds.CPU.warning").value(70));
    }
}
