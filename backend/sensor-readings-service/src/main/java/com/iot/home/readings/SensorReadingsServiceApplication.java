package com.iot.home.readings;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class SensorReadingsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(SensorReadingsServiceApplication.class, args);
    }
}
