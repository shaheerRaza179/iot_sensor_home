package com.iot.home.readings.consumer;

import com.iot.home.readings.dto.SensorReadingEvent;
import com.iot.home.readings.service.SensorReadingService;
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
public class SensorReadingConsumer {
    
    private final SensorReadingService sensorReadingService;
    
    @KafkaListener(topics = "iot-sensor-readings", groupId = "sensor-readings-group")
    public void consumeSensorReading(
            @Payload SensorReadingEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        log.debug("Received sensor reading from partition {} offset {}: {}", partition, offset, event);
        
        try {
            if (event == null || event.getValue() == null) {
                log.warn("Received null event or value, skipping");
                return;
            }
            sensorReadingService.processReading(event);
        } catch (Exception e) {
            log.error("Error processing sensor reading: {}", event, e);
            throw new org.springframework.kafka.listener.ListenerExecutionFailedException(
                "Failed to process sensor reading", e);
        }
    }
}
