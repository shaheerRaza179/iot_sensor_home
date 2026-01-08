package com.iot.home.alerts.service;

import com.iot.home.alerts.dto.HomeModeResponse;
import com.iot.home.alerts.entity.HomeMode;
import com.iot.home.alerts.repository.HomeModeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class HomeModeService {
    
    private final HomeModeRepository homeModeRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    public HomeModeResponse getCurrentMode() {
        HomeMode currentMode = homeModeRepository.findCurrentMode()
                .orElse(HomeMode.builder()
                        .mode("HOME")
                        .updatedAt(Instant.now())
                        .build());
        
        return HomeModeResponse.builder()
                .mode(currentMode.getMode())
                .updatedAt(currentMode.getUpdatedAt())
                .status("success")
                .build();
    }
    
    public HomeModeResponse changeMode(String newMode) {
        // Validate mode
        if (!isValidMode(newMode)) {
            throw new IllegalArgumentException("Invalid mode. Must be HOME or AWAY");
        }
        
        // Get existing mode or create new
        HomeMode homeMode = homeModeRepository.findCurrentMode()
                .orElse(HomeMode.builder().build());
        
        // Update mode
        homeMode.setMode(newMode.toUpperCase());
        homeMode.setUpdatedAt(Instant.now());
        
        HomeMode saved = homeModeRepository.save(homeMode);
        log.info("🏠 Home mode changed to: {} at {}", saved.getMode(), saved.getUpdatedAt());
        
        // Publish home mode change to Kafka for other services
        publishHomeModeChange(saved);
        
        return HomeModeResponse.builder()
                .mode(saved.getMode())
                .updatedAt(saved.getUpdatedAt())
                .status("success")
                .build();
    }
    
    private void publishHomeModeChange(HomeMode homeMode) {
        try {
            Map<String, Object> homeModeEvent = Map.of(
                    "mode", homeMode.getMode(),
                    "updatedAt", homeMode.getUpdatedAt().toString(),
                    "timestamp", Instant.now().toString()
            );
            
            kafkaTemplate.send("iot-home-mode-changes", "home-mode", homeModeEvent)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("📤 Published home mode change to Kafka: {}", homeMode.getMode());
                        } else {
                            log.error("❌ Failed to publish home mode change to Kafka", ex);
                        }
                    });
        } catch (Exception e) {
            log.error("❌ Error publishing home mode change", e);
        }
    }
    
    private boolean isValidMode(String mode) {
        return mode != null && 
               (mode.equalsIgnoreCase("HOME") || mode.equalsIgnoreCase("AWAY"));
    }
}