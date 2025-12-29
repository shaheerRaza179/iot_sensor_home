package iot_sensor_home.service;

import iot_sensor_home.dto.AlertDto;
import iot_sensor_home.dto.SensorReadingDto;
import iot_sensor_home.entity.SensorAlert;
import iot_sensor_home.repository.SensorAlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {
    
    private final SensorAlertRepository alertRepository;
    private final SSEService sseService;
    private final KafkaProducerService kafkaProducerService;
    
    // Home mode - in real app this would be managed by user settings
    private volatile String homeMode = "HOME"; // HOME or AWAY
    
    @Async
    public void checkForAnomalies(SensorReadingDto reading) {
        log.debug("=== ALERT: Checking anomalies for sensor: {} - {} = {} ===", 
                reading.getId(), reading.getType(), reading.getValue());
        
        AlertDto alert = null;
        
        switch (reading.getType()) {
            case "temperature":
                alert = checkTemperature(reading);
                break;
            case "gas":
                alert = checkGas(reading);
                break;
            case "smoke":
                alert = checkSmoke(reading);
                break;
            case "motion":
                alert = checkMotion(reading);
                break;
            case "humidity":
                alert = checkHumidity(reading);
                break;
            case "power":
                alert = checkPower(reading);
                break;
            default:
                log.debug("=== ALERT: No anomaly check for sensor type: {} ===", reading.getType());
        }
        
        if (alert != null) {
            log.info("=== ALERT: ANOMALY DETECTED! Generating alert: {} ===", alert.getType());
            saveAndBroadcastAlert(alert);
        } else {
            log.debug("=== ALERT: No anomaly detected for: {} ===", reading.getId());
        }
    }
    
    private AlertDto checkTemperature(SensorReadingDto reading) {
        double temp = ((Number) reading.getValue()).doubleValue();
        log.debug("Checking temperature: {}°C in {}", temp, reading.getRoom());
        if (temp > 30) {
            log.info("HIGH TEMPERATURE ALERT triggered: {}°C in {}", temp, reading.getRoom());
            return createAlert("HIGH_TEMPERATURE", 
                "Temperature too high: " + temp + "°C", 
                reading.getRoom(), "WARNING", temp);
        }
        return null;
    }
    
    private AlertDto checkGas(SensorReadingDto reading) {
        double gas = ((Number) reading.getValue()).doubleValue();
        if (gas > 400) {
            return createAlert("GAS_LEAKAGE", 
                "Dangerous gas levels detected: " + gas + "ppm", 
                reading.getRoom(), "CRITICAL", gas);
        }
        return null;
    }
    
    private AlertDto checkSmoke(SensorReadingDto reading) {
        boolean smoke = (Boolean) reading.getValue();
        if (smoke) {
            return createAlert("SMOKE_DETECTED", 
                "Smoke detected in " + reading.getRoom(), 
                reading.getRoom(), "CRITICAL", 1.0);
        }
        return null;
    }
    
    private AlertDto checkMotion(SensorReadingDto reading) {
        boolean motion = (Boolean) reading.getValue();
        if (motion && "AWAY".equals(homeMode)) {
            return createAlert("MOTION_DETECTED_AWAY_MODE", 
                "Motion detected while house is in Away mode", 
                reading.getRoom(), "WARNING", 1.0);
        }
        return null;
    }
    
    private AlertDto checkHumidity(SensorReadingDto reading) {
        double humidity = ((Number) reading.getValue()).doubleValue();
        if (humidity > 80) {
            return createAlert("HIGH_HUMIDITY", 
                "Humidity above optimal levels: " + humidity + "%", 
                reading.getRoom(), "INFO", humidity);
        }
        return null;
    }
    
    private AlertDto checkPower(SensorReadingDto reading) {
        double power = ((Number) reading.getValue()).doubleValue();
        if (power > 1800) {
            return createAlert("POWER_SPIKE", 
                "Power consumption spike: " + power + "W", 
                reading.getRoom(), "WARNING", power);
        }
        return null;
    }
    
    private AlertDto createAlert(String type, String description, String room, String severity, double value) {
        AlertDto alert = new AlertDto();
        alert.setId(UUID.randomUUID().toString());
        alert.setType(type);
        alert.setDescription(description);
        alert.setRoom(room);
        alert.setSeverity(severity);
        java.time.Instant now = java.time.Instant.now(); // Use UTC instant for proper timezone handling
        alert.setTimestamp(now);
        alert.setDetectedAt(now);
        return alert;
    }
    
    private void saveAndBroadcastAlert(AlertDto alertDto) {
        log.info("=== ALERT PROCESSING START ===");
        log.info("Alert generated: Type={}, Room={}, Severity={}, Description={}", 
                alertDto.getType(), alertDto.getRoom(), alertDto.getSeverity(), alertDto.getDescription());
        
        // Save to database
        SensorAlert alert = new SensorAlert();
        alert.setSensorId(alertDto.getId());
        alert.setAlertType(alertDto.getType());
        alert.setDescription(alertDto.getDescription());
        alert.setRoom(alertDto.getRoom());
        alert.setSeverity(alertDto.getSeverity());
        // Convert Instant to LocalDateTime for database storage
        alert.setDetectedAt(java.time.LocalDateTime.ofInstant(alertDto.getTimestamp(), java.time.ZoneId.systemDefault()));
        
        SensorAlert saved = alertRepository.save(alert);
        log.info("Alert saved to database with ID: {}", saved.getId());
        
        // Send to Kafka
        try {
            kafkaProducerService.sendAlert(alertDto);
            log.info("Alert sent to Kafka successfully");
        } catch (Exception e) {
            log.error("Failed to send alert to Kafka", e);
        }
        
        // Send real-time update via SSE
        try {
            log.info("Sending alert via SSE...");
            sseService.sendAlert(alertDto);
            log.info("Alert SSE broadcast completed");
        } catch (Exception e) {
            log.error("Failed to send alert via SSE", e);
        }
        
        log.info("=== ALERT PROCESSING END ===");
    }
    
    public List<AlertDto> getRecentAlerts(int hours) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        return alertRepository.findRecentAlerts(since)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<AlertDto> getAllAlerts() {
        return alertRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<AlertDto> getAlertsByRoom(String room) {
        return alertRepository.findByRoomOrderByDetectedAtDesc(room)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public void deleteAlert(Long id) {
        if (alertRepository.existsById(id)) {
            alertRepository.deleteById(id);
            log.info("Alert {} deleted", id);
        } else {
            throw new RuntimeException("Alert not found with id: " + id);
        }
    }
    
    public void setHomeMode(String mode) {
        this.homeMode = mode;
        log.info("Home mode changed to: {}", mode);
    }
    
    public String getHomeMode() {
        return homeMode;
    }
    
    private AlertDto convertToDto(SensorAlert alert) {
        AlertDto dto = new AlertDto();
        dto.setId(alert.getId().toString());
        dto.setType(alert.getAlertType());
        dto.setDescription(alert.getDescription());
        dto.setRoom(alert.getRoom());
        dto.setSeverity(alert.getSeverity());
        // Convert LocalDateTime to Instant using system default zone for proper UTC handling
        java.time.Instant instant = alert.getDetectedAt().atZone(java.time.ZoneId.systemDefault()).toInstant();
        dto.setTimestamp(instant);
        dto.setDetectedAt(instant);
        return dto;
    }
    
    public void clearAllAlerts() {
        log.info("Clearing all alerts");
        alertRepository.deleteAll();
    }
    
    public boolean acknowledgeAlert(String alertId) {
        try {
            Long id = Long.parseLong(alertId);
            if (alertRepository.existsById(id)) {
                alertRepository.deleteById(id);
                log.info("Alert {} acknowledged and removed", alertId);
                return true;
            }
            return false;
        } catch (NumberFormatException e) {
            log.error("Invalid alert ID format: {}", alertId);
            return false;
        }
    }
    
    public void createTestAlert(String room, String type, String severity) {
        log.info("Creating test alert: {} in {} with severity {}", type, room, severity);
        
        String description = switch (type) {
            case "HIGH_TEMPERATURE" -> "Test: High temperature alert";
            case "GAS_LEAKAGE" -> "Test: Gas leakage detected";
            case "SMOKE_DETECTED" -> "Test: Smoke alarm triggered";
            case "MOTION_DETECTED_AWAY_MODE" -> "Test: Motion detected while away";
            case "HIGH_HUMIDITY" -> "Test: High humidity levels";
            case "POWER_SPIKE" -> "Test: Power consumption spike";
            default -> "Test alert: " + type;
        };
        
        AlertDto testAlert = createAlert(type, description, room, severity, 0.0);
        saveAndBroadcastAlert(testAlert);
    }
}