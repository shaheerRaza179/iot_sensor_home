package com.iot.home.alerts.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.iot.home.alerts.dto.AlertEvent;
import com.iot.home.alerts.service.AnomalyDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlertConsumer {
    
    private final AnomalyDetectionService anomalyDetectionService;
    
    @KafkaListener(topics = "iot-sensor-alerts", groupId = "sensor-alerts-group")
    public void consumeAlert(
            @Payload String alertJson,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        log.info("📨 Received alert from Kafka topic - partition {} offset {}: {}", partition, offset, alertJson);
        
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
            AlertEvent event = objectMapper.readValue(alertJson, AlertEvent.class);
            
            log.info("🔔 Alert received via Kafka topic: {} - {} in {} (already processed by Streams)", 
                    event.getType(), event.getSeverity(), event.getRoom());
            
            // Note: Alert is already processed by Kafka Streams and saved to database
            // This consumer is just for monitoring/logging purposes
            
        } catch (Exception e) {
            log.error("❌ Error parsing alert from Kafka topic: {}", alertJson, e);
            // Don't throw exception to avoid reprocessing
        }
    }
}