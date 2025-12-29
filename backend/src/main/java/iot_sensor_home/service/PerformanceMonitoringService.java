package iot_sensor_home.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PerformanceMonitoringService {
    
    private final SSEService sseService;
    private long lastSensorUpdateCount = 0;
    private long lastAlertCount = 0;
    
    @Scheduled(fixedRate = 60000) // Every minute
    public void logPerformanceMetrics() {
        int sensorConnections = sseService.getSensorConnectionCount();
        int alertConnections = sseService.getAlertConnectionCount();
        
        log.info("=== PERFORMANCE METRICS ===");
        log.info("Active SSE Connections - Sensors: {}, Alerts: {}", sensorConnections, alertConnections);
        log.info("JVM Memory - Used: {}MB, Max: {}MB, Free: {}MB", 
                (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1024 / 1024,
                Runtime.getRuntime().maxMemory() / 1024 / 1024,
                Runtime.getRuntime().freeMemory() / 1024 / 1024);
        log.info("===========================");
    }
    
    @Scheduled(fixedRate = 10000) // Every 10 seconds
    public void checkConnectionHealth() {
        int sensorConnections = sseService.getSensorConnectionCount();
        int alertConnections = sseService.getAlertConnectionCount();
        
        if (sensorConnections == 0 && alertConnections == 0) {
            log.warn("No active SSE connections detected!");
        }
    }
}