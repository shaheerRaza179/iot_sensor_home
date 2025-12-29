package iot_sensor_home.service;

import iot_sensor_home.config.KafkaConfig;
import iot_sensor_home.dto.KafkaSensorMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {
    
    private final SensorService sensorService;
    private final ObjectMapper objectMapper;
    
    @KafkaListener(topics = KafkaConfig.SENSOR_READINGS_TOPIC, groupId = "iot-sensor-group")
    public void consumeSensorReading(String message) {
        try {
            log.debug("Received sensor reading from Kafka: {}", message);
            KafkaSensorMessage sensorMessage = objectMapper.readValue(message, KafkaSensorMessage.class);
            
            // Log timestamp for debugging
            if (sensorMessage.getTimestamp() != null) {
                log.debug("Processing sensor reading with timestamp: {}", sensorMessage.getTimestamp());
            } else {
                log.warn("Sensor reading received without timestamp, will use current time");
            }
            
            sensorService.processSensorReading(sensorMessage);
        } catch (Exception e) {
            log.error("Failed to process sensor reading from Kafka: {}", message, e);
        }
    }
    
    @KafkaListener(topics = KafkaConfig.SENSOR_ALERTS_TOPIC, groupId = "iot-sensor-group")
    public void consumeAlert(String message) {
        try {
            log.info("Received alert from Kafka: {}", message);
            // Process alert if needed (e.g., send notifications, update UI, etc.)
        } catch (Exception e) {
            log.error("Failed to process alert from Kafka: {}", message, e);
        }
    }
}