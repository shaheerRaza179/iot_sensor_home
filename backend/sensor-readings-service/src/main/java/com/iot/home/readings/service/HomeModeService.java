package com.iot.home.readings.service;

import com.iot.home.readings.entity.HomeMode;
import com.iot.home.readings.repository.HomeModeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class HomeModeService {
    
    private final HomeModeRepository homeModeRepository;
    
    public HomeMode getCurrentMode() {
        return homeModeRepository.findCurrentMode()
                .orElse(HomeMode.builder()
                        .mode("HOME")
                        .updatedAt(Instant.now())
                        .build());
    }
    
    @Transactional
    public HomeMode changeMode(String newMode) {
        log.info("🏠 Changing home mode to: {}", newMode);
        
        // Try to get existing mode record, or create new if none exists
        HomeMode homeMode = homeModeRepository.findCurrentMode()
                .orElse(HomeMode.builder()
                        .mode("HOME")
                        .updatedAt(Instant.now())
                        .build());
        
        // Update the mode and timestamp
        homeMode.setMode(newMode.toUpperCase());
        homeMode.setUpdatedAt(Instant.now());
        
        HomeMode saved = homeModeRepository.save(homeMode);
        log.info("✅ Home mode changed to: {} (ID: {})", saved.getMode(), saved.getId());
        
        return saved;
    }
}