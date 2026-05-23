package com.example.dashboard.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AlertEventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void silenceDurationMatchesConfiguredWindow() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/alert-events/sample")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "host", "node-test",
                                "resourceType", "CPU",
                                "severity", "WARNING",
                                "value", 88
                        ))))
                .andExpect(status().isOk())
                .andReturn();

        String id = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .get("id").asText();

        MvcResult silenceResult = mockMvc.perform(post("/api/alert-events/" + id + "/silence"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.action").value("SILENCED"))
                .andReturn();

        String silencedUntilStr = objectMapper.readTree(silenceResult.getResponse().getContentAsString())
                .get("event").get("silencedUntil").asText();
        Instant silencedUntil = Instant.parse(silencedUntilStr);

        // Default silent window is 10 minutes; silencedUntil should be ~10 min from now
        long minutesUntilExpiry = Duration.between(Instant.now(), silencedUntil).toMinutes();
        assertThat(minutesUntilExpiry).isBetween(9L, 10L);
    }
}
