package com.iot.home.readings.service;

import com.iot.home.readings.dto.SensorReadingEvent;
import com.iot.home.readings.dto.SensorReadingResponse;
import com.iot.home.readings.entity.SensorReading;
import com.iot.home.readings.repository.SensorReadingRepository;
import com.iot.home.readings.repository.HomeModeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensorReadingService {
    
    private final SensorReadingRepository repository;
    private final HomeModeRepository homeModeRepository;
    private final Sinks.Many<SensorReadingResponse> sensorSink = Sinks.many().multicast().onBackpressureBuffer(256, false);
    
    @Transactional
    public void processReading(SensorReadingEvent event) {
        log.info("📥 Processing reading: {} - {} = {} {}", 
                event.getRoom(), event.getType(), event.getValue(), event.getUnit());
        
        // Get current home mode with better error handling
        String currentMode;
        try {
            currentMode = homeModeRepository.findCurrentMode()
                    .map(mode -> {
                        log.debug("🏠 Retrieved home mode from DB: {}", mode.getMode());
                        return mode.getMode();
                    })
                    .orElse("HOME");
            
            if ("HOME".equals(currentMode)) {
                log.debug("🏠 Using default HOME mode (no record found or query failed)");
            }
        } catch (Exception e) {
            log.error("❌ Error retrieving home mode, defaulting to HOME", e);
            currentMode = "HOME";
        }
        
        String status = calculateStatus(event.getType(), event.getValue());
        
        SensorReading entity = SensorReading.builder()
                .sensorId(event.getSensorId())
                .room(event.getRoom())
                .type(event.getType())
                .value(event.getValue())
                .unit(event.getUnit())
                .status(status)
                .mode(currentMode)
                .eventTimestamp(event.getTimestamp() != null ? event.getTimestamp() : Instant.now())
                .build();
        
        SensorReading saved = repository.save(entity);
        log.info("✅ Saved sensor reading to database: {} - {} = {} (Mode: {}, ID: {})", 
                saved.getRoom(), saved.getType(), saved.getValue(), saved.getMode(), saved.getId());
        
        SensorReadingResponse response = toResponse(saved);
        sensorSink.tryEmitNext(response);
    }
    
    public Flux<SensorReadingResponse> streamReadings() {
        // Create heartbeat to keep connection alive
        Flux<SensorReadingResponse> heartbeat = Flux.interval(Duration.ofSeconds(15))
                .map(tick -> SensorReadingResponse.builder()
                        .id("heartbeat")
                        .room("system")
                        .type("heartbeat")
                        .value(tick)
                        .unit("")
                        .status("normal")
                        .lastUpdated(Instant.now())
                        .build());
        
        return Flux.merge(sensorSink.asFlux(), heartbeat)
                .doOnSubscribe(s -> log.info("Client subscribed to sensor stream"))
                .doOnCancel(() -> log.info("Client unsubscribed from sensor stream"));
    }
    
    public List<SensorReadingResponse> getLatestReadings() {
        return repository.findLatestReadingsPerSensor().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public List<SensorReadingResponse> getReadingsByRoom(String room) {
        return repository.findByRoomOrderByEventTimestampDesc(room).stream()
                .limit(100)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    private String calculateStatus(String type, BigDecimal value) {
        if (value == null) return "normal";
        double v = value.doubleValue();
        
        return switch (type.toLowerCase()) {
            case "temperature" -> v > 30 ? "critical" : v > 27 ? "warning" : "normal";
            case "humidity" -> v > 80 ? "critical" : v > 70 ? "warning" : "normal";
            case "gas" -> v > 400 ? "critical" : v > 300 ? "warning" : "normal";
            case "smoke" -> v >= 1 ? "critical" : "normal";
            case "motion" -> "normal";
            case "power" -> v > 1800 ? "critical" : v > 1500 ? "warning" : "normal";
            default -> "normal";
        };
    }
    
    private SensorReadingResponse toResponse(SensorReading entity) {
        Object value = entity.getValue();
        if ("motion".equals(entity.getType()) || "smoke".equals(entity.getType())) {
            value = entity.getValue().compareTo(BigDecimal.ZERO) > 0;
        }
        
        return SensorReadingResponse.builder()
                .id(entity.getRoom() + "-" + entity.getType())
                .room(entity.getRoom())
                .type(entity.getType())
                .value(value)
                .unit(entity.getUnit())
                .status(entity.getStatus())
                .homeMode(entity.getMode())
                .lastUpdated(entity.getEventTimestamp())
                .build();
    }
}
