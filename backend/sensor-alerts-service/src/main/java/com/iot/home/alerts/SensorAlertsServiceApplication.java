package com.iot.home.alerts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.EnableKafkaStreams;

@SpringBootApplication
@EnableKafka
@EnableKafkaStreams
public class SensorAlertsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(SensorAlertsServiceApplication.class, args);
    }
}
