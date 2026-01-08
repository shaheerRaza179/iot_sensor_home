package com.iot.home.alerts.controller;

import com.iot.home.alerts.dto.AlertResponse;
import com.iot.home.alerts.entity.HomeMode;
import com.iot.home.alerts.repository.HomeModeRepository;
import com.iot.home.alerts.service.AnomalyDetectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AlertController {
    
    private final AnomalyDetectionService anomalyDetectionService;
    private final HomeModeRepository homeModeRepository;
    
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<AlertResponse> streamAlerts() {
        return anomalyDetectionService.streamAlerts();
    }
    
    @GetMapping("/latest")
    public List<AlertResponse> getLatestAlerts(@RequestParam(defaultValue = "50") int limit) {
        return anomalyDetectionService.getLatestAlerts(limit);
    }
    
    @GetMapping("/room/{room}")
    public List<AlertResponse> getAlertsByRoom(@PathVariable String room) {
        return anomalyDetectionService.getAlertsByRoom(room);
    }
    
    @GetMapping("/mode")
    public Map<String, String> getHomeMode() {
        String mode = homeModeRepository.findCurrentMode()
                .map(HomeMode::getMode)
                .orElse("HOME");
        return Map.of("mode", mode);
    }
    
    @PostMapping("/mode")
    public Map<String, String> setHomeMode(@RequestBody Map<String, String> request) {
        String newMode = request.getOrDefault("mode", "HOME").toUpperCase();
        HomeMode homeMode = homeModeRepository.findCurrentMode()
                .orElse(HomeMode.builder().build());
        homeMode.setMode(newMode);
        homeModeRepository.save(homeMode);
        return Map.of("mode", newMode);
    }
}
