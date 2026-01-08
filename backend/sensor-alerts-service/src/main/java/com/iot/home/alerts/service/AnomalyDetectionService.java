package com.iot.home.alerts.service;

import com.iot.home.alerts.dto.AlertEvent;
import com.iot.home.alerts.dto.AlertResponse;
import com.iot.home.alerts.dto.SensorReadingEvent;
import com.iot.home.alerts.entity.SensorAlert;
import com.iot.home.alerts.repository.HomeModeRepository;
import com.iot.home.alerts.repository.SensorAlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnomalyDetectionService {
    
    private final SensorAlertRepository alertRepository;
    private final HomeModeRepository homeModeRepository;
    private final Sinks.Many<AlertResponse> alertSink = Sinks.many().multicast().onBackpressureBuffer(256, false);
    
    @Value("${anomaly.thresholds.temperature-high:28.0}")
    private double temperatureHigh;
    
    @Value("${anomaly.thresholds.temperature-warning:26.0}")
    private double temperatureWarning;
    
    @Value("${anomaly.thresholds.humidity-high:75.0}")
    private double humidityHigh;
    
    @Value("${anomaly.thresholds.humidity-warning:65.0}")
    private double humidityWarning;
    
    @Value("${anomaly.thresholds.gas-critical:250.0}")
    private double gasCritical;
    
    @Value("${anomaly.thresholds.gas-warning:150.0}")
    private double gasWarning;
    
    @Value("${anomaly.thresholds.power-critical:1000.0}")
    private double powerCritical;
    
    @Value("${anomaly.thresholds.power-warning:800.0}")
    private double powerWarning;
    
    @Value("${anomaly.detection.window-seconds:15}")
    private int detectionWindowSeconds;
    
    private Instant lastAnomalyCheck = Instant.now();
    
    public Optional<AlertEvent> detectAnomaly(SensorReadingEvent reading) {
        if (reading == null || reading.getValue() == null) {
            log.warn("⚠️ Received null reading or value, skipping anomaly detection");
            return Optional.empty();
        }
        
        double value = reading.getValue().doubleValue();
        String type = reading.getType().toLowerCase();
        
        log.debug("🔍 Checking anomaly for {} in {} with value {}", type, reading.getRoom(), value);
        
        Optional<AlertEvent> result = switch (type) {
            case "temperature" -> detectTemperatureAnomaly(reading, value);
            case "humidity" -> detectHumidityAnomaly(reading, value);
            case "gas" -> detectGasAnomaly(reading, value);
            case "smoke" -> detectSmokeAnomaly(reading, value);
            case "motion" -> detectMotionAnomaly(reading, value);
            case "power" -> detectPowerAnomaly(reading, value);
            case "door" -> detectDoorAnomaly(reading, value);
            case "vibration" -> detectVibrationAnomaly(reading, value);
            default -> {
                log.debug("Unknown sensor type: {}", type);
                yield Optional.empty();
            }
        };
        
        if (result.isPresent()) {
            log.info("🚨 Anomaly detected: {} in {}", result.get().getType(), reading.getRoom());
        }
        
        return result;
    }
    
    private Optional<AlertEvent> detectTemperatureAnomaly(SensorReadingEvent reading, double value) {
        if (value > temperatureHigh) {
            return Optional.of(createAlert(reading, "HIGH_TEMPERATURE", 
                    String.format("Temperature too high (%.1f°C) in %s", value, reading.getRoom()),
                    "CRITICAL"));
        } else if (value > temperatureWarning) {
            return Optional.of(createAlert(reading, "HIGH_TEMPERATURE",
                    String.format("Temperature elevated (%.1f°C) in %s", value, reading.getRoom()),
                    "WARNING"));
        }
        return Optional.empty();
    }
    
    private Optional<AlertEvent> detectHumidityAnomaly(SensorReadingEvent reading, double value) {
        if (value > humidityHigh) {
            return Optional.of(createAlert(reading, "HIGH_HUMIDITY",
                    String.format("Humidity critically high (%.1f%%) in %s", value, reading.getRoom()),
                    "WARNING"));
        } else if (value > humidityWarning) {
            return Optional.of(createAlert(reading, "HIGH_HUMIDITY",
                    String.format("Humidity above optimal (%.1f%%) in %s", value, reading.getRoom()),
                    "INFO"));
        }
        return Optional.empty();
    }
    
    private Optional<AlertEvent> detectGasAnomaly(SensorReadingEvent reading, double value) {
        if (value > gasCritical) {
            return Optional.of(createAlert(reading, "GAS_LEAKAGE",
                    String.format("Gas levels dangerously high (%.0f ppm) in %s", value, reading.getRoom()),
                    "CRITICAL"));
        } else if (value > gasWarning) {
            return Optional.of(createAlert(reading, "GAS_LEAKAGE",
                    String.format("Elevated gas levels (%.0f ppm) in %s", value, reading.getRoom()),
                    "WARNING"));
        }
        return Optional.empty();
    }
    
    private Optional<AlertEvent> detectSmokeAnomaly(SensorReadingEvent reading, double value) {
        if (value >= 1) {
            return Optional.of(createAlert(reading, "SMOKE_DETECTED",
                    String.format("Smoke detected in %s - Fire hazard!", reading.getRoom()),
                    "CRITICAL"));
        }
        return Optional.empty();
    }
    
    private Optional<AlertEvent> detectMotionAnomaly(SensorReadingEvent reading, double value) {
        if (value >= 1) {
            boolean isAwayMode;
            try {
                isAwayMode = homeModeRepository.findCurrentMode()
                        .map(mode -> {
                            log.debug("🏠 Motion detection - current mode: {}", mode.getMode());
                            return "AWAY".equalsIgnoreCase(mode.getMode());
                        })
                        .orElse(false);
            } catch (Exception e) {
                log.error("❌ Error checking home mode for motion detection, assuming HOME mode", e);
                isAwayMode = false;
            }
            
            if (isAwayMode) {
                return Optional.of(createAlert(reading, "MOTION_DETECTED_AWAY_MODE",
                        String.format("🚨 SECURITY BREACH: Motion detected in %s while house is in Away Mode!", reading.getRoom()),
                        "CRITICAL"));
            } else {
                return Optional.of(createAlert(reading, "MOTION_DETECTED",
                        String.format("Motion detected in %s", reading.getRoom()),
                        "INFO"));
            }
        }
        return Optional.empty();
    }
    
    private Optional<AlertEvent> detectPowerAnomaly(SensorReadingEvent reading, double value) {
        if (value > powerCritical) {
            return Optional.of(createAlert(reading, "POWER_SPIKE",
                    String.format("Power consumption spike (%.0fW) in %s", value, reading.getRoom()),
                    "CRITICAL"));
        } else if (value > powerWarning) {
            return Optional.of(createAlert(reading, "POWER_SPIKE",
                    String.format("High power consumption (%.0fW) in %s", value, reading.getRoom()),
                    "WARNING"));
        }
        return Optional.empty();
    }
    
    private Optional<AlertEvent> detectDoorAnomaly(SensorReadingEvent reading, double value) {
        if (value >= 1) {
            boolean isAwayMode;
            try {
                isAwayMode = homeModeRepository.findCurrentMode()
                        .map(mode -> {
                            log.debug("🏠 Door detection - current mode: {}", mode.getMode());
                            return "AWAY".equalsIgnoreCase(mode.getMode());
                        })
                        .orElse(false);
            } catch (Exception e) {
                log.error("❌ Error checking home mode for door detection, assuming HOME mode", e);
                isAwayMode = false;
            }
            
            if (isAwayMode) {
                return Optional.of(createAlert(reading, "DOOR_OPENED_AWAY_MODE",
                        String.format("🚨 SECURITY BREACH: Door/Window opened in %s while house is in Away Mode!", reading.getRoom()),
                        "CRITICAL"));
            } else {
                return Optional.of(createAlert(reading, "DOOR_OPENED",
                        String.format("Door/Window opened in %s", reading.getRoom()),
                        "INFO"));
            }
        }
        return Optional.empty();
    }
    
    private Optional<AlertEvent> detectVibrationAnomaly(SensorReadingEvent reading, double value) {
        if (value >= 1) {
            boolean isAwayMode;
            try {
                isAwayMode = homeModeRepository.findCurrentMode()
                        .map(mode -> {
                            log.debug("🏠 Vibration detection - current mode: {}", mode.getMode());
                            return "AWAY".equalsIgnoreCase(mode.getMode());
                        })
                        .orElse(false);
            } catch (Exception e) {
                log.error("❌ Error checking home mode for vibration detection, assuming HOME mode", e);
                isAwayMode = false;
            }
            
            if (isAwayMode) {
                return Optional.of(createAlert(reading, "VIBRATION_DETECTED_AWAY_MODE",
                        String.format("🚨 SECURITY BREACH: Vibration detected in %s while house is in Away Mode!", reading.getRoom()),
                        "WARNING"));
            } else {
                return Optional.of(createAlert(reading, "VIBRATION_DETECTED",
                        String.format("Vibration detected in %s", reading.getRoom()),
                        "INFO"));
            }
        }
        return Optional.empty();
    }
    
    private AlertEvent createAlert(SensorReadingEvent reading, String alertType, String description, String severity) {
        return AlertEvent.builder()
                .id("alert-" + UUID.randomUUID().toString().substring(0, 8))
                .sensorId(reading.getSensorId())
                .type(alertType)
                .description(description)
                .room(reading.getRoom())
                .value(reading.getValue())
                .severity(severity)
                .timestamp(Instant.now())
                .build();
    }
    
    private boolean isAwayMode() {
        return homeModeRepository.findCurrentMode()
                .map(mode -> "AWAY".equalsIgnoreCase(mode.getMode()))
                .orElse(false);
    }
    
    @Transactional
    public void processAlert(AlertEvent alert) {
        // Get current home mode with better error handling
        String currentMode;
        try {
            currentMode = homeModeRepository.findCurrentMode()
                    .map(mode -> {
                        log.debug("🏠 Retrieved home mode from DB for alert: {}", mode.getMode());
                        return mode.getMode();
                    })
                    .orElse("HOME");
            
            if ("HOME".equals(currentMode)) {
                log.debug("🏠 Using default HOME mode for alert (no record found or query failed)");
            }
        } catch (Exception e) {
            log.error("❌ Error retrieving home mode for alert, defaulting to HOME", e);
            currentMode = "HOME";
        }
        
        SensorAlert entity = SensorAlert.builder()
                .sensorId(alert.getSensorId())
                .alertType(alert.getType())
                .description(alert.getDescription())
                .value(alert.getValue())
                .room(alert.getRoom())
                .severity(alert.getSeverity())
                .mode(currentMode)
                .detectedAt(alert.getTimestamp())
                .build();
        
        SensorAlert saved = alertRepository.save(entity);
        log.info("✅ Alert saved to database: {} - {} (Mode: {}, ID: {})", alert.getType(), alert.getRoom(), currentMode, saved.getId());
        
        AlertResponse response = toResponse(alert);
        alertSink.tryEmitNext(response);
    }
    
    public Flux<AlertResponse> streamAlerts() {
        // Create heartbeat to keep connection alive
        Flux<AlertResponse> heartbeat = Flux.interval(Duration.ofSeconds(15))
                .map(tick -> AlertResponse.builder()
                        .id("heartbeat")
                        .type("HEARTBEAT")
                        .description("Connection alive")
                        .room("system")
                        .timestamp(Instant.now())
                        .severity("INFO")
                        .build());
        
        return Flux.merge(alertSink.asFlux(), heartbeat)
                .doOnSubscribe(s -> log.info("Client subscribed to alerts stream"))
                .doOnCancel(() -> log.info("Client unsubscribed from alerts stream"));
    }
    
    public List<AlertResponse> getLatestAlerts(int limit) {
        return alertRepository.findLatestAlerts(limit).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public List<AlertResponse> getAlertsByRoom(String room) {
        return alertRepository.findByRoomOrderByDetectedAtDesc(room).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    private AlertResponse toResponse(AlertEvent alert) {
        // Get current home mode for the response
        String currentMode = homeModeRepository.findCurrentMode()
                .map(mode -> mode.getMode())
                .orElse("HOME");
        
        return AlertResponse.builder()
                .id(alert.getId())
                .type(alert.getType())
                .description(alert.getDescription())
                .room(alert.getRoom())
                .timestamp(alert.getTimestamp())
                .severity(alert.getSeverity())
                .homeMode(currentMode)
                .build();
    }
    
    private AlertResponse toResponse(SensorAlert entity) {
        return AlertResponse.builder()
                .id("alert-" + entity.getId())
                .type(entity.getAlertType())
                .description(entity.getDescription())
                .room(entity.getRoom())
                .timestamp(entity.getDetectedAt())
                .severity(entity.getSeverity())
                .homeMode(entity.getMode())
                .build();
    }
}