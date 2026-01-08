package com.iot.home.simulator.service;

import com.iot.home.simulator.dto.SensorReadingEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensorSimulatorService {
    
    private final KafkaTemplate<String, SensorReadingEvent> kafkaTemplate;
    
    @Value("${simulator.anomaly-probability:0.30}")
    private double anomalyProbability;
    
    @Value("${simulator.away-mode-motion-probability:0.80}")
    private double awayModeMotionProbability;
    
    private static final String[] ROOMS = {"Living Room", "Kitchen", "Bedroom 1", "Bedroom 2", "Bathroom"};
    
    private static final String TOPIC = "iot-sensor-readings";
    private static final String[] SENSOR_TYPES = {"temperature", "humidity", "gas", "smoke", "motion", "power", "door", "vibration"};
    
    private final Map<String, Double> baseTemperatures = new HashMap<>();
    private final Map<String, Double> baseHumidity = new HashMap<>();
    private final Map<String, Double> basePower = new HashMap<>();
    
    // Current home mode (will be fetched from API)
    private String currentHomeMode = "HOME";
    
    @Scheduled(fixedDelayString = "${simulator.interval-ms:2000}")
    public void generateSensorReadings() {
        // Fetch current home mode
        fetchCurrentHomeMode();
        
        int sensorsToUpdate = ThreadLocalRandom.current().nextInt(3, 8);
        Set<String> updatedSensors = new HashSet<>();
        
        for (int i = 0; i < sensorsToUpdate; i++) {
            String room = ROOMS[ThreadLocalRandom.current().nextInt(ROOMS.length)];
            String type = SENSOR_TYPES[ThreadLocalRandom.current().nextInt(SENSOR_TYPES.length)];
            String sensorKey = room + "-" + type;
            
            if (updatedSensors.contains(sensorKey)) continue;
            updatedSensors.add(sensorKey);
            
            SensorReadingEvent event = generateReading(room, type);
            
            kafkaTemplate.send(TOPIC, event.getSensorId(), event)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("📤 Sent [{}]: {} - {} = {} {}", 
                                    currentHomeMode, event.getRoom(), event.getType(), event.getValue(), event.getUnit());
                        } else {
                            log.error("❌ Failed to send sensor reading", ex);
                        }
                    });
        }
    }
    
    private void fetchCurrentHomeMode() {
        try {
            // Fetch actual home mode from API Gateway
            RestTemplate restTemplate = new RestTemplate();
            String url = "http://api-gateway:8080/api/home-mode/current";
            
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String mode = (String) response.getBody().get("mode");
                if (mode != null) {
                    currentHomeMode = mode;
                    log.info("🏠 Fetched home mode from API: {}", currentHomeMode);
                    return;
                }
            }
        } catch (Exception e) {
            log.debug("Could not fetch home mode from API, using simulation: {}", e.getMessage());
        }
        
        // Fallback: Simulate mode changes for testing
        if (ThreadLocalRandom.current().nextDouble() < 0.15) { // 15% chance to change mode
            currentHomeMode = "AWAY".equals(currentHomeMode) ? "HOME" : "AWAY";
            log.info("🏠 Simulated home mode change to: {}", currentHomeMode);
        }
    }
    
    private SensorReadingEvent generateReading(String room, String type) {
        BigDecimal value;
        String unit;
        boolean generateAnomaly = ThreadLocalRandom.current().nextDouble() < anomalyProbability;
        
        switch (type) {
            case "temperature" -> {
                double base = baseTemperatures.computeIfAbsent(room, k -> 
                        room.equals("Kitchen") ? 24.0 : room.equals("Bathroom") ? 22.0 : 21.0);
                double variation = ThreadLocalRandom.current().nextDouble(-2, 2);
                double temp = generateAnomaly ? 
                        ThreadLocalRandom.current().nextDouble(29, 35) : // Higher anomaly range for detection
                        base + variation;
                baseTemperatures.put(room, Math.max(18, Math.min(26, base + variation * 0.1)));
                value = BigDecimal.valueOf(temp).setScale(1, RoundingMode.HALF_UP);
                unit = "°C";
            }
            case "humidity" -> {
                double base = baseHumidity.computeIfAbsent(room, k -> 
                        room.equals("Bathroom") ? 65.0 : room.equals("Kitchen") ? 55.0 : 45.0);
                double variation = ThreadLocalRandom.current().nextDouble(-5, 5);
                double humidity = generateAnomaly ? 
                        ThreadLocalRandom.current().nextDouble(80, 95) : 
                        base + variation;
                baseHumidity.put(room, Math.max(30, Math.min(70, base + variation * 0.1)));
                value = BigDecimal.valueOf(humidity).setScale(1, RoundingMode.HALF_UP);
                unit = "%";
            }
            case "gas" -> {
                double baseGas = room.equals("Kitchen") ? 100 : 30;
                double gas = generateAnomaly ? 
                        ThreadLocalRandom.current().nextDouble(300, 500) : // Higher anomaly range for detection
                        baseGas + ThreadLocalRandom.current().nextDouble(-10, 30);
                value = BigDecimal.valueOf(Math.max(0, gas)).setScale(0, RoundingMode.HALF_UP);
                unit = "ppm";
            }
            case "smoke" -> {
                // Enhanced smoke detection for away mode
                double smokeProbability;
                if ("AWAY".equals(currentHomeMode)) {
                    // Higher smoke probability in away mode (security concern)
                    smokeProbability = generateAnomaly ? 0.7 : 0.05;
                } else {
                    smokeProbability = generateAnomaly ? 0.3 : 0.01;
                }
                double smokeValue = ThreadLocalRandom.current().nextDouble() < smokeProbability ? 1 : 0;
                value = BigDecimal.valueOf(smokeValue);
                unit = "";
                
                if (smokeValue == 1) {
                    log.warn("🔥 SMOKE DETECTED in {} (Mode: {}) - FIRE HAZARD!", room, currentHomeMode);
                }
            }
            case "motion" -> {
                double motionProbability;
                if ("AWAY".equals(currentHomeMode)) {
                    // High motion probability in AWAY mode (security alerts)
                    motionProbability = awayModeMotionProbability;
                    log.debug("🚨 AWAY MODE: High motion probability ({}) for {}", motionProbability, room);
                } else {
                    // Normal motion probability in HOME mode
                    motionProbability = 0.25;
                }
                double motionValue = ThreadLocalRandom.current().nextDouble() < motionProbability ? 1 : 0;
                value = BigDecimal.valueOf(motionValue);
                unit = "";
                
                if (motionValue == 1) {
                    if ("AWAY".equals(currentHomeMode)) {
                        log.warn("🚨 SECURITY ALERT: Motion detected in {} while house is in AWAY MODE!", room);
                    } else {
                        log.info("🚶 Motion detected in {} (Mode: {})", room, currentHomeMode);
                    }
                }
            }
            case "power" -> {
                double base = basePower.computeIfAbsent(room, k -> 
                        room.equals("Kitchen") ? 800.0 : room.equals("Living Room") ? 400.0 : 150.0);
                double variation = ThreadLocalRandom.current().nextDouble(-100, 100);
                double power = generateAnomaly ? 
                        ThreadLocalRandom.current().nextDouble(1800, 2500) : // Higher spike for detection
                        base + variation;
                basePower.put(room, Math.max(50, Math.min(1000, base + variation * 0.1)));
                value = BigDecimal.valueOf(Math.max(50, power)).setScale(0, RoundingMode.HALF_UP);
                unit = "W";
                
                if (power > 1500) {
                    log.warn("⚡ HIGH POWER CONSUMPTION: {}W in {} (Mode: {})", power, room, currentHomeMode);
                }
            }
            case "door" -> {
                // Door/Window sensor - enhanced for away mode
                double doorProbability;
                if ("AWAY".equals(currentHomeMode)) {
                    // Higher door activity in away mode (security concern)
                    doorProbability = generateAnomaly ? 0.6 : 0.02;
                } else {
                    doorProbability = 0.15; // Normal door activity in home mode
                }
                double doorValue = ThreadLocalRandom.current().nextDouble() < doorProbability ? 1 : 0;
                value = BigDecimal.valueOf(doorValue);
                unit = "";
                
                if (doorValue == 1) {
                    if ("AWAY".equals(currentHomeMode)) {
                        log.warn("🚪 SECURITY ALERT: Door/Window opened in {} while house is in AWAY MODE!", room);
                    } else {
                        log.info("🚪 Door/Window activity in {} (Mode: {})", room, currentHomeMode);
                    }
                }
            }
            case "vibration" -> {
                // Vibration sensor for security
                double vibrationProbability;
                if ("AWAY".equals(currentHomeMode)) {
                    vibrationProbability = generateAnomaly ? 0.5 : 0.01;
                } else {
                    vibrationProbability = 0.05;
                }
                double vibrationValue = ThreadLocalRandom.current().nextDouble() < vibrationProbability ? 1 : 0;
                value = BigDecimal.valueOf(vibrationValue);
                unit = "";
                
                if (vibrationValue == 1) {
                    if ("AWAY".equals(currentHomeMode)) {
                        log.warn("📳 SECURITY ALERT: Vibration detected in {} while house is in AWAY MODE!", room);
                    } else {
                        log.info("📳 Vibration detected in {} (Mode: {})", room, currentHomeMode);
                    }
                }
            }
            default -> {
                value = BigDecimal.ZERO;
                unit = "";
            }
        }
        
        return SensorReadingEvent.builder()
                .sensorId(generateSensorId(room, type))
                .room(room)
                .type(type)
                .value(value)
                .unit(unit)
                .timestamp(Instant.now())
                .build();
    }
    
    private String generateSensorId(String room, String type) {
        String prefix = switch (type) {
            case "temperature" -> "TMP";
            case "humidity" -> "HUM";
            case "gas" -> "GAS";
            case "smoke" -> "SMK";
            case "motion" -> "MOT";
            case "power" -> "PWR";
            case "door" -> "DOR";
            case "vibration" -> "VIB";
            default -> "SEN";
        };
        String roomCode = room.replaceAll("[^A-Za-z0-9]", "").substring(0, Math.min(3, room.length())).toUpperCase();
        return prefix + "-" + roomCode + "-" + String.format("%02d", Math.abs(room.hashCode() % 100));
    }
}
