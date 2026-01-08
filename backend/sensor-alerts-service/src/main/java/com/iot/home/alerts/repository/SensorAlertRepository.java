package com.iot.home.alerts.repository;

import com.iot.home.alerts.entity.SensorAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface SensorAlertRepository extends JpaRepository<SensorAlert, Long> {
    
    List<SensorAlert> findByRoomOrderByDetectedAtDesc(String room);
    
    List<SensorAlert> findByAlertTypeOrderByDetectedAtDesc(String alertType);
    
    @Query("SELECT sa FROM SensorAlert sa WHERE sa.detectedAt >= :since ORDER BY sa.detectedAt DESC")
    List<SensorAlert> findRecentAlerts(@Param("since") Instant since);
    
    @Query(value = "SELECT * FROM sensor_alerts ORDER BY detected_at DESC LIMIT :limit", nativeQuery = true)
    List<SensorAlert> findLatestAlerts(@Param("limit") int limit);
    
    @Query("SELECT COUNT(sa) FROM SensorAlert sa WHERE sa.severity = :severity AND sa.detectedAt >= :since")
    long countBySeveritySince(@Param("severity") String severity, @Param("since") Instant since);
}
