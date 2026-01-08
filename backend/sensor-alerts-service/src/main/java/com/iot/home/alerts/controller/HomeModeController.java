package com.iot.home.alerts.controller;

import com.iot.home.alerts.dto.HomeModeRequest;
import com.iot.home.alerts.dto.HomeModeResponse;
import com.iot.home.alerts.service.HomeModeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/home-mode")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080"})
public class HomeModeController {
    
    private final HomeModeService homeModeService;
    
    @GetMapping("/current")
    public ResponseEntity<HomeModeResponse> getCurrentMode() {
        log.info("📱 Getting current home mode");
        HomeModeResponse response = homeModeService.getCurrentMode();
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/change")
    public ResponseEntity<HomeModeResponse> changeMode(@RequestBody HomeModeRequest request) {
        log.info("🏠 Changing home mode to: {}", request.getMode());
        HomeModeResponse response = homeModeService.changeMode(request.getMode());
        log.info("✅ Home mode changed successfully to: {}", response.getMode());
        return ResponseEntity.ok(response);
    }
}