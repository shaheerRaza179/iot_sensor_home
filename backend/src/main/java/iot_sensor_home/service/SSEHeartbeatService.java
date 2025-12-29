package iot_sensor_home.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SSEHeartbeatService {
    
    private final SSEService sseService;
    
    // Send heartbeat every 30 seconds to keep connections alive
    @Scheduled(fixedRate = 30000)
    public void sendHeartbeat() {
        try {
            sseService.sendHeartbeat();
        } catch (Exception e) {
            log.error("Error sending SSE heartbeat", e);
        }
    }
}