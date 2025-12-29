package iot_sensor_home.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SensorReadingDto {
    private String id;
    private String room;
    private String type;
    private Object value;
    private String unit;
    private String status;
    
    // Use Instant for proper UTC timezone handling
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant lastUpdated;
}