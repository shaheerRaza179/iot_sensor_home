package iot_sensor_home.repository;

import iot_sensor_home.entity.SensorAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SensorAlertRepository extends JpaRepository<SensorAlert, Long> {
    
    List<SensorAlert> findByRoomOrderByDetectedAtDesc(String room);
    
    List<SensorAlert> findByAlertTypeOrderByDetectedAtDesc(String alertType);
    
    List<SensorAlert> findBySeverityOrderByDetectedAtDesc(String severity);
    
    @Query("SELECT sa FROM SensorAlert sa WHERE sa.detectedAt >= :since ORDER BY sa.detectedAt DESC")
    List<SensorAlert> findRecentAlerts(@Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(sa) FROM SensorAlert sa WHERE sa.severity = 'CRITICAL'")
    long countCriticalAlerts();
    
    @Query("SELECT COUNT(DISTINCT sa.room) FROM SensorAlert sa WHERE sa.detectedAt >= :since")
    long countRoomsWithRecentAlerts(@Param("since") LocalDateTime since);
}