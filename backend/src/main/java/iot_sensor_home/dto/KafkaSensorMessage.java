package iot_sensor_home.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KafkaSensorMessage {
    private String sensorId;
    private String room;
    private String type;
    private Double value;
    
    // Keep LocalDateTime for Kafka messages as they come from simulator
    // The conversion to UTC happens in SensorService when creating DTOs
    private LocalDateTime timestamp;
}