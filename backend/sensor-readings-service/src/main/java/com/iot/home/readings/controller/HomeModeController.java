package com.iot.home.readings.controller;

import com.iot.home.readings.entity.HomeMode;
import com.iot.home.readings.service.HomeModeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/home-mode")
@RequiredArgsConstructor
@Slf4j
public class HomeModeController {
    
    private final HomeModeService homeModeService;
    
    @GetMapping("/current")
    public ResponseEntity<Map<String, Object>> getCurrentMode() {
        HomeMode currentMode = homeModeService.getCurrentMode();
        
        return ResponseEntity.ok(Map.of(
                "mode", currentMode.getMode(),
                "updatedAt", currentMode.getUpdatedAt(),
                "status", "success"
        ));
    }
    
    @PostMapping("/change")
    public ResponseEntity<Map<String, Object>> changeMode(@RequestBody Map<String, String> request) {
        String newMode = request.get("mode");
        
        if (newMode == null || (!newMode.equalsIgnoreCase("HOME") && !newMode.equalsIgnoreCase("AWAY"))) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Invalid mode. Must be HOME or AWAY",
                    "status", "error"
            ));
        }
        
        HomeMode updatedMode = homeModeService.changeMode(newMode);
        
        return ResponseEntity.ok(Map.of(
                "mode", updatedMode.getMode(),
                "updatedAt", updatedMode.getUpdatedAt(),
                "status", "success"
        ));
    }
}