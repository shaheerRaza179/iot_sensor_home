package iot_sensor_home.service;

import iot_sensor_home.dto.KafkaSensorMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensorSimulatorService {
    
    private final KafkaProducerService kafkaProducerService;
    private final Random random = new Random();
    private boolean isFirstRun = true;
    
    private final List<String> rooms = Arrays.asList(
        "Living Room", "Kitchen", "Bedroom1", "Bedroom2", "Bathroom"
    );
    
    private final List<String> sensorTypes = Arrays.asList(
        "temperature", "humidity", "gas", "smoke", "motion"
    );
    
    private void generateInitialReadings() {
        log.info("Generating initial sensor readings...");
        for (String room : rooms) {
            for (String type : sensorTypes) {
                KafkaSensorMessage reading = generateSensorReading(room, type);
                kafkaProducerService.sendSensorReading(reading);
                log.info("Initial reading sent: {} - {} = {}", room, type, reading.getValue());
            }
        }
    }
    
    @Scheduled(fixedRate = 5000, initialDelay = 2000)
    public void simulateSensorReadings() {
        log.info("=== SIMULATOR: Generating scheduled sensor readings... ===");
        
        // First time - generate initial readings for all rooms and sensors
        if (isFirstRun) {
            // Generate initial readings asynchronously to avoid blocking
            generateInitialReadingsAsync();
            isFirstRun = false;
            return;
        }
        
        // Regular scheduled readings
        int numReadings = random.nextInt(2) + 3;
        log.info("=== SIMULATOR: Generating {} random sensor readings ===", numReadings);
        
        for (int i = 0; i < numReadings; i++) {
            String room = rooms.get(random.nextInt(rooms.size()));
            String type = sensorTypes.get(random.nextInt(sensorTypes.size()));
            
            KafkaSensorMessage message = generateSensorReading(room, type);
            kafkaProducerService.sendSensorReading(message);
            log.info("=== SIMULATOR: Scheduled reading sent: {} - {} = {} ===", room, type, message.getValue());
        }
        
        log.info("=== SIMULATOR: Completed scheduled readings batch ===");
    }
    
    private void generateInitialReadingsAsync() {
        // Send initial readings in smaller batches to avoid overwhelming the system
        log.info("Generating initial sensor readings asynchronously...");
        
        int batchSize = 5;
        int delay = 0;
        
        for (int i = 0; i < rooms.size(); i++) {
            String room = rooms.get(i);
            final int roomIndex = i;
            
            // Schedule each room's sensors with a small delay
            new Thread(() -> {
                try {
                    Thread.sleep(roomIndex * 200); // 200ms delay between rooms
                    for (String type : sensorTypes) {
                        KafkaSensorMessage reading = generateSensorReading(room, type);
                        kafkaProducerService.sendSensorReading(reading);
                        log.info("Initial reading sent: {} - {} = {}", room, type, reading.getValue());
                        Thread.sleep(50); // Small delay between sensors
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("Initial readings generation interrupted for room: {}", room);
                }
            }).start();
        }
    }
    
    // Generate anomalous readings every 15 seconds for testing alerts
    @Scheduled(fixedRate = 15000)
    public void simulateAnomalousReadings() {
        log.info("=== SIMULATOR: Generating anomalous readings for alerts... ===");
        
        // High temperature (guaranteed)
        KafkaSensorMessage highTemp = new KafkaSensorMessage(
            "Kitchen-temperature",
            "Kitchen", 
            "temperature",
            32.5 + random.nextDouble() * 5, // 32.5-37.5°C
            LocalDateTime.now()
        );
        kafkaProducerService.sendSensorReading(highTemp);
        log.info("=== SIMULATOR: High temperature alert sent: {}°C in {} ===", highTemp.getValue(), highTemp.getRoom());
        
        // Gas leakage (50% chance)
        if (random.nextBoolean()) {
            KafkaSensorMessage gasLeak = new KafkaSensorMessage(
                "Kitchen-gas",
                "Kitchen",
                "gas",
                450 + random.nextDouble() * 200, // 450-650 ppm
                LocalDateTime.now()
            );
            kafkaProducerService.sendSensorReading(gasLeak);
            log.info("=== SIMULATOR: Gas leakage alert sent: {} ppm in {} ===", gasLeak.getValue(), gasLeak.getRoom());
        }
        
        // Smoke detection (30% chance)
        if (random.nextInt(10) < 3) {
            KafkaSensorMessage smoke = new KafkaSensorMessage(
                "Living Room-smoke",
                "Living Room",
                "smoke",
                1.0, // Smoke detected
                LocalDateTime.now()
            );
            kafkaProducerService.sendSensorReading(smoke);
            log.info("=== SIMULATOR: Smoke detection alert sent in {} ===", smoke.getRoom());
        }
        
        log.info("=== SIMULATOR: Completed anomalous readings generation ===");
    }
    
    private KafkaSensorMessage generateSensorReading(String room, String type) {
        String sensorId = room + "-" + type;
        double value = generateRealisticValue(type);
        
        return new KafkaSensorMessage(
            sensorId,
            room,
            type,
            value,
            LocalDateTime.now()
        );
    }
    
    private double generateRealisticValue(String type) {
        switch (type) {
            case "temperature":
                return 18 + random.nextDouble() * 12; // 18-30°C
            case "humidity":
                return 30 + random.nextDouble() * 40; // 30-70%
            case "gas":
                return random.nextDouble() * 300; // 0-300 ppm (normal)
            case "smoke":
                return random.nextInt(10) == 0 ? 1.0 : 0.0; // 10% chance of smoke
            case "motion":
                return random.nextBoolean() ? 1.0 : 0.0; // Motion detected or not
            default:
                return random.nextDouble() * 100;
        }
    }
}