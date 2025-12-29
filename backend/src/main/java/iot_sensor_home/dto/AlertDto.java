package iot_sensor_home.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertDto {
    private String id;
    private String type;
    private String description;
    private String room;
    
    // Use Instant for proper UTC timezone handling - serializes as ISO-8601 with Z suffix
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant timestamp;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant detectedAt;
    
    private String severity;
}