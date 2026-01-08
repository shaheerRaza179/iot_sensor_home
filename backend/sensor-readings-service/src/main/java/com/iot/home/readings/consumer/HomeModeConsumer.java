package com.iot.home.readings.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iot.home.readings.entity.HomeMode;
import com.iot.home.readings.repository.HomeModeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class HomeModeConsumer {
    
    private final HomeModeRepository homeModeRepository;
    private final ObjectMapper objectMapper;
    
    @KafkaListener(topics = "iot-home-mode-changes", groupId = "sensor-readings-service", containerFactory = "homeModeKafkaListenerContainerFactory")
    public void handleHomeModeChange(String message) {
        try {
            log.info("📥 Received home mode change: {}", message);
            
            Map<String, Object> homeModeEvent = objectMapper.readValue(message, Map.class);
            String mode = (String) homeModeEvent.get("mode");
            String updatedAtStr = (String) homeModeEvent.get("updatedAt");
            
            if (mode != null) {
                // Update local home mode
                HomeMode homeMode = homeModeRepository.findCurrentMode()
                        .orElse(HomeMode.builder().build());
                
                homeMode.setMode(mode);
                homeMode.setUpdatedAt(updatedAtStr != null ? Instant.parse(updatedAtStr) : Instant.now());
                
                homeModeRepository.save(homeMode);
                log.info("✅ Updated local home mode to: {}", mode);
            }
            
        } catch (Exception e) {
            log.error("❌ Failed to process home mode change: {}", message, e);
        }
    }
}