package iot_sensor_home.service;

import iot_sensor_home.dto.AlertDto;
import iot_sensor_home.dto.SensorReadingDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
public class SSEService {
    
    private final ObjectMapper objectMapper;
    private final CopyOnWriteArrayList<SseEmitter> sensorEmitters = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<SseEmitter> alertEmitters = new CopyOnWriteArrayList<>();
    
    public SseEmitter createSensorStream() {
        SseEmitter emitter = new SseEmitter(0L); // No timeout like alert stream
        sensorEmitters.add(emitter);
        
        emitter.onCompletion(() -> {
            sensorEmitters.remove(emitter);
            log.info("Sensor SSE connection completed. Remaining connections: {}", sensorEmitters.size());
        });
        emitter.onTimeout(() -> {
            sensorEmitters.remove(emitter);
            log.info("Sensor SSE connection timed out. Remaining connections: {}", sensorEmitters.size());
        });
        emitter.onError((ex) -> {
            log.error("SSE sensor stream error: {}", ex.getMessage());
            sensorEmitters.remove(emitter);
        });
        
        // Send initial connection confirmation immediately
        try {
            // Send as default events so frontend receives them
            emitter.send(SseEmitter.event()
                    .data("{\"status\":\"connected\",\"type\":\"sensor\"}"));
            
            // Send a heartbeat immediately to establish connection
            emitter.send(SseEmitter.event()
                    .data("{\"type\":\"heartbeat\",\"timestamp\":\"" + java.time.LocalDateTime.now() + "\"}"));
        } catch (Exception e) {
            log.error("Failed to send initial sensor connection event: {}", e.getMessage());
            sensorEmitters.remove(emitter);
            throw new RuntimeException("Failed to establish SSE connection", e);
        }
        
        log.info("New sensor SSE connection established. Total connections: {}", sensorEmitters.size());
        return emitter;
    }
    
    public SseEmitter createAlertStream() {
        SseEmitter emitter = new SseEmitter(0L); // No timeout
        alertEmitters.add(emitter);
        
        emitter.onCompletion(() -> {
            alertEmitters.remove(emitter);
            log.info("Alert SSE connection completed. Remaining connections: {}", alertEmitters.size());
        });
        emitter.onTimeout(() -> {
            alertEmitters.remove(emitter);
            log.info("Alert SSE connection timed out. Remaining connections: {}", alertEmitters.size());
        });
        emitter.onError((ex) -> {
            log.error("SSE alert stream error", ex);
            alertEmitters.remove(emitter);
        });
        
        // Send initial connection confirmation
        try {
            // Send as default event so frontend receives it
            emitter.send(SseEmitter.event()
                    .data("{\"status\":\"connected\",\"type\":\"alert\"}"));
        } catch (IOException e) {
            log.error("Failed to send initial alert connection event", e);
            alertEmitters.remove(emitter);
        }
        
        log.info("New alert SSE connection established. Total connections: {}", alertEmitters.size());
        return emitter;
    }
    
    public void sendSensorUpdate(SensorReadingDto reading) {
        if (sensorEmitters.isEmpty()) {
            log.warn("=== SSE: No sensor connections available to send update ===");
            return;
        }
        
        try {
            String json = objectMapper.writeValueAsString(reading);
            log.info("=== SSE: Sending sensor update: {} to {} connections ===", reading.getId(), sensorEmitters.size());
            log.debug("=== SSE: Sensor data: {} ===", json);
            
            // Send to all connections with better error handling
            int successCount = 0;
            int failedCount = 0;
            
            // Use iterator to safely remove failed connections
            var iterator = sensorEmitters.iterator();
            while (iterator.hasNext()) {
                SseEmitter emitter = iterator.next();
                try {
                    // Send as DEFAULT event (no name) so frontend onmessage receives it
                    emitter.send(SseEmitter.event()
                            .data(json)
                            .reconnectTime(1000));
                    successCount++;
                } catch (Exception e) {
                    log.warn("=== SSE: Removing failed sensor connection: {} ===", e.getMessage());
                    iterator.remove();
                    failedCount++;
                    
                    // Complete the emitter properly
                    try {
                        emitter.complete();
                    } catch (Exception ex) {
                        log.debug("Error completing emitter", ex);
                    }
                }
            }
            
            log.info("=== SSE: Sensor update sent: {} successful, {} failed, {} remaining connections ===", 
                    successCount, failedCount, sensorEmitters.size());
        } catch (Exception e) {
            log.error("=== SSE: Error sending sensor update ===", e);
        }
    }
    
    public void sendAlert(AlertDto alert) {
        if (alertEmitters.isEmpty()) {
            log.warn("No SSE alert connections available to send alert: {}", alert.getType());
            return;
        }
        
        try {
            String json = objectMapper.writeValueAsString(alert);
            log.info("Sending ALERT via SSE: {} - {} to {} connections", alert.getType(), alert.getDescription(), alertEmitters.size());
            log.debug("SSE alert data: {}", json);
            
            // Send to all alert connections immediately
            int successCount = 0;
            int failedCount = 0;
            
            for (SseEmitter emitter : alertEmitters) {
                try {
                    // Send as DEFAULT event (no name) so frontend onmessage receives it
                    emitter.send(SseEmitter.event()
                            .data(json)
                            .reconnectTime(1000));
                    successCount++;
                } catch (IOException e) {
                    log.debug("Failed to send alert to SSE client", e);
                    alertEmitters.remove(emitter);
                    failedCount++;
                }
            }
            
            log.info("Alert sent successfully: {} successful, {} failed, {} remaining connections", 
                    successCount, failedCount, alertEmitters.size());
        } catch (Exception e) {
            log.error("Error sending alert via SSE", e);
        }
    }
    
    public int getSensorConnectionCount() {
        return sensorEmitters.size();
    }
    
    public int getAlertConnectionCount() {
        return alertEmitters.size();
    }
    
    public void sendHeartbeat() {
        String timestamp = java.time.LocalDateTime.now().toString();
        String heartbeatData = "{\"type\":\"heartbeat\",\"timestamp\":\"" + timestamp + "\"}";
        
        // Send to sensor connections
        if (!sensorEmitters.isEmpty()) {
            sensorEmitters.removeIf(emitter -> {
                try {
                    emitter.send(SseEmitter.event()
                            .name("heartbeat")
                            .data(heartbeatData));
                    return false;
                } catch (Exception e) {
                    log.debug("Removing dead sensor SSE connection");
                    return true;
                }
            });
        }
        
        // Send to alert connections
        if (!alertEmitters.isEmpty()) {
            alertEmitters.removeIf(emitter -> {
                try {
                    emitter.send(SseEmitter.event()
                            .name("heartbeat")
                            .data(heartbeatData));
                    return false;
                } catch (Exception e) {
                    log.debug("Removing dead alert SSE connection");
                    return true;
                }
            });
        }
        
        log.debug("Heartbeat sent to {} sensor and {} alert connections", 
                sensorEmitters.size(), alertEmitters.size());
    }
    
    public void sendTestMessage(String testJson) {
        log.info("Sending test message to {} sensor connections", sensorEmitters.size());
        
        var iterator = sensorEmitters.iterator();
        int successCount = 0;
        int failedCount = 0;
        
        while (iterator.hasNext()) {
            SseEmitter emitter = iterator.next();
            try {
                emitter.send(SseEmitter.event()
                        .name("test")
                        .data(testJson));
                successCount++;
                log.info("Test message sent successfully to connection");
            } catch (Exception e) {
                log.error("Failed to send test message: {}", e.getMessage());
                iterator.remove();
                failedCount++;
                try {
                    emitter.complete();
                } catch (Exception ex) {
                    log.debug("Error completing emitter", ex);
                }
            }
        }
        
        log.info("Test message results: {} successful, {} failed, {} remaining", 
                successCount, failedCount, sensorEmitters.size());
    }
}