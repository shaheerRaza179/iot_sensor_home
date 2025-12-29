package iot_sensor_home.service;

import iot_sensor_home.config.KafkaConfig;
import iot_sensor_home.dto.AlertDto;
import iot_sensor_home.dto.KafkaSensorMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    public void sendSensorReading(KafkaSensorMessage message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            kafkaTemplate.send(KafkaConfig.SENSOR_READINGS_TOPIC, message.getSensorId(), json);
            log.debug("Sent sensor reading to Kafka: {}", message.getSensorId());
        } catch (Exception e) {
            log.error("Failed to send sensor reading to Kafka", e);
        }
    }
    
    public void sendAlert(AlertDto alert) {
        try {
            String json = objectMapper.writeValueAsString(alert);
            kafkaTemplate.send(KafkaConfig.SENSOR_ALERTS_TOPIC, alert.getId(), json);
            log.debug("Sent alert to Kafka: {}", alert.getId());
        } catch (Exception e) {
            log.error("Failed to send alert to Kafka", e);
        }
    }
}