package com.example.dashboard.controller;

import com.example.dashboard.dto.AlertConfigUpdateRequest;
import com.example.dashboard.dto.AlertConfigView;
import com.example.dashboard.service.AlertConfigService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/alert-config")
public class AlertConfigController {
    private final AlertConfigService service;

    public AlertConfigController(AlertConfigService service) {
        this.service = service;
    }

    @GetMapping
    public AlertConfigView get() {
        return service.getView();
    }

    @PutMapping
    public AlertConfigView update(@RequestBody AlertConfigUpdateRequest config) throws IOException {
        return service.updateConfig(config);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleValidation(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
