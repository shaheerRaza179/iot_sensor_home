package com.iot.home.alerts.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.iot.home.alerts.dto.AlertEvent;
import com.iot.home.alerts.dto.SensorReadingEvent;
import com.iot.home.alerts.service.AnomalyDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.kstream.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.annotation.KafkaStreamsDefaultConfiguration;
import org.springframework.kafka.config.KafkaStreamsConfiguration;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Configuration
@EnableKafkaStreams
@RequiredArgsConstructor
@Slf4j
public class KafkaStreamsConfig {
    
    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;
    
    private final AnomalyDetectionService anomalyDetectionService;
    
    @Bean(name = KafkaStreamsDefaultConfiguration.DEFAULT_STREAMS_CONFIG_BEAN_NAME)
    public KafkaStreamsConfiguration kStreamsConfig() {
        Map<String, Object> props = new HashMap<>();
        props.put(StreamsConfig.APPLICATION_ID_CONFIG, "sensor-alerts-streams");
        props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass());
        props.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.String().getClass());
        props.put(StreamsConfig.COMMIT_INTERVAL_MS_CONFIG, 1000);
        props.put(StreamsConfig.NUM_STREAM_THREADS_CONFIG, 1);
        props.put(StreamsConfig.PROCESSING_GUARANTEE_CONFIG, StreamsConfig.AT_LEAST_ONCE);
        props.put(StreamsConfig.REPLICATION_FACTOR_CONFIG, 1);
        return new KafkaStreamsConfiguration(props);
    }
    
    @Bean
    public KStream<String, AlertEvent> kStream(StreamsBuilder streamsBuilder) {
        log.info("🚀 Starting Kafka Streams topology for anomaly detection");
        
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        
        // Simple string-based processing
        KStream<String, String> inputStream = streamsBuilder
                .stream("iot-sensor-readings", Consumed.with(Serdes.String(), Serdes.String()));
        
        KStream<String, AlertEvent> alertStream = inputStream
                .peek((key, value) -> log.debug("📥 Raw Kafka message: {}", value))
                .mapValues(jsonString -> {
                    try {
                        SensorReadingEvent reading = objectMapper.readValue(jsonString, SensorReadingEvent.class);
                        log.debug("✅ Parsed reading: {} - {} = {} {}", 
                                reading.getRoom(), reading.getType(), reading.getValue(), reading.getUnit());
                        return reading;
                    } catch (Exception e) {
                        log.error("❌ Failed to parse: {}", jsonString, e);
                        return null;
                    }
                })
                .filter((key, reading) -> {
                    boolean isValid = reading != null && reading.getValue() != null;
                    if (!isValid) {
                        log.warn("⚠️ Filtered out invalid reading");
                    }
                    return isValid;
                })
                .peek((key, reading) -> log.info("🔍 Processing: {} - {} = {} {}", 
                        reading.getRoom(), reading.getType(), reading.getValue(), reading.getUnit()))
                .flatMapValues(reading -> {
                    Optional<AlertEvent> alert = anomalyDetectionService.detectAnomaly(reading);
                    if (alert.isPresent()) {
                        AlertEvent alertEvent = alert.get();
                        log.info("🚨 ANOMALY DETECTED: {} in {} - {} (Value: {})", 
                                alertEvent.getType(), alertEvent.getRoom(), 
                                alertEvent.getDescription(), alertEvent.getValue());
                        return java.util.List.of(alertEvent);
                    } else {
                        log.debug("✅ Normal reading: {} - {} = {}", 
                                reading.getRoom(), reading.getType(), reading.getValue());
                        return java.util.List.of();
                    }
                })
                .peek((key, alert) -> {
                    log.info("📤 Processing alert: {} - {} in {}", 
                            alert.getType(), alert.getSeverity(), alert.getRoom());
                    // Process alert for SSE streaming
                    try {
                        anomalyDetectionService.processAlert(alert);
                        log.info("✅ Alert processed for SSE streaming");
                    } catch (Exception e) {
                        log.error("❌ Failed to process alert for SSE", e);
                    }
                });
        
        // Send alerts to Kafka topic
        alertStream
                .mapValues(alert -> {
                    try {
                        String alertJson = objectMapper.writeValueAsString(alert);
                        log.debug("📤 Sending alert to Kafka: {}", alertJson);
                        return alertJson;
                    } catch (Exception e) {
                        log.error("❌ Failed to serialize alert: {}", alert, e);
                        return null;
                    }
                })
                .filter((key, alertJson) -> alertJson != null)
                .to("iot-sensor-alerts", Produced.with(Serdes.String(), Serdes.String()));
        
        log.info("✅ Kafka Streams topology configured successfully");
        return alertStream;
    }
}
