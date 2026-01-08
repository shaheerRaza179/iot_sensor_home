package com.iot.home.simulator.service;

import com.iot.home.simulator.dto.SensorReadingEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class AwayModeAnomalyService {
    
    private final KafkaTemplate<String, SensorReadingEvent> kafkaTemplate;
    private static final String TOPIC = "iot-sensor-readings";
    private static final String[] ROOMS = {"Living Room", "Kitchen", "Bedroom 1", "Bedroom 2", "Bathroom"};
    private static final String[] AWAY_MODE_SENSORS = {"motion", "door", "vibration", "smoke", "gas"};
    
    private String currentHomeMode = "HOME";
    
    @Scheduled(fixedRate = 15000) // Every 15 seconds
    public void generateAwayModeAnomalies() {
        // Fetch current home mode
        fetchCurrentHomeMode();
        
        // Only generate anomalies in AWAY mode
        if (!"AWAY".equals(currentHomeMode)) {
            log.debug("🏠 Home mode is {}, skipping away mode anomaly generation", currentHomeMode);
            return;
        }
        
        log.info("🚨 AWAY MODE ACTIVE - Generating security anomalies...");
        
        // Generate 1-3 anomalies every 15 seconds in away mode
        int anomaliesToGenerate = ThreadLocalRandom.current().nextInt(1, 4);
        
        for (int i = 0; i < anomaliesToGenerate; i++) {
            String room = ROOMS[ThreadLocalRandom.current().nextInt(ROOMS.length)];
            String sensorType = AWAY_MODE_SENSORS[ThreadLocalRandom.current().nextInt(AWAY_MODE_SENSORS.length)];
            
            SensorReadingEvent anomalyEvent = generateAwayModeAnomaly(room, sensorType);
            
            kafkaTemplate.send(TOPIC, anomalyEvent.getSensorId(), anomalyEvent)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.warn("🚨 AWAY MODE ANOMALY SENT: {} - {} = {} {} in {}", 
                                    anomalyEvent.getType().toUpperCase(), 
                                    anomalyEvent.getRoom(), 
                                    anomalyEvent.getValue(), 
                                    anomalyEvent.getUnit(),
                                    currentHomeMode);
                        } else {
                            log.error("❌ Failed to send away mode anomaly", ex);
                        }
                    });
        }
    }
    
    private void fetchCurrentHomeMode() {
        try {
            RestTemplate restTemplate = new RestTemplate();
            String url = "http://api-gateway:8080/api/home-mode/current";
            
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String mode = (String) response.getBody().get("mode");
                if (mode != null) {
                    currentHomeMode = mode;
                    return;
                }
            }
        } catch (Exception e) {
            log.debug("Could not fetch home mode from API: {}", e.getMessage());
        }
    }
    
    private SensorReadingEvent generateAwayModeAnomaly(String room, String sensorType) {
        BigDecimal value;
        String unit;
        
        switch (sensorType) {
            case "motion" -> {
                value = BigDecimal.ONE; // Motion detected
                unit = "";
                log.warn("🚶 GENERATING AWAY MODE MOTION ANOMALY in {}", room);
            }
            case "door" -> {
                value = BigDecimal.ONE; // Door/Window opened
                unit = "";
                log.warn("🚪 GENERATING AWAY MODE DOOR ANOMALY in {}", room);
            }
            case "vibration" -> {
                value = BigDecimal.ONE; // Vibration detected
                unit = "";
                log.warn("📳 GENERATING AWAY MODE VIBRATION ANOMALY in {}", room);
            }
            case "smoke" -> {
                value = BigDecimal.ONE; // Smoke detected
                unit = "";
                log.warn("🔥 GENERATING AWAY MODE SMOKE ANOMALY in {}", room);
            }
            case "gas" -> {
                // High gas levels
                double gasLevel = ThreadLocalRandom.current().nextDouble(300, 500);
                value = BigDecimal.valueOf(gasLevel);
                unit = "ppm";
                log.warn("💨 GENERATING AWAY MODE GAS ANOMALY in {} - {} ppm", room, gasLevel);
            }
            default -> {
                value = BigDecimal.ONE;
                unit = "";
            }
        }
        
        return SensorReadingEvent.builder()
                .sensorId(generateSensorId(room, sensorType))
                .room(room)
                .type(sensorType)
                .value(value)
                .unit(unit)
                .timestamp(Instant.now())
                .build();
    }
    
    private String generateSensorId(String room, String type) {
        String prefix = switch (type) {
            case "motion" -> "MOT";
            case "door" -> "DOR";
            case "vibration" -> "VIB";
            case "smoke" -> "SMK";
            case "gas" -> "GAS";
            default -> "SEN";
        };
        String roomCode = room.replaceAll("[^A-Za-z0-9]", "").substring(0, Math.min(3, room.length())).toUpperCase();
        return prefix + "-" + roomCode + "-" + String.format("%02d", Math.abs(room.hashCode() % 100));
    }
}