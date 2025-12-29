package iot_sensor_home.repository;

import iot_sensor_home.entity.SensorReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {
    
    List<SensorReading> findByRoomOrderByEventTimestampDesc(String room);
    
    List<SensorReading> findByTypeOrderByEventTimestampDesc(String type);
    
    Optional<SensorReading> findFirstBySensorIdOrderByEventTimestampDesc(String sensorId);
    
    @Query("SELECT sr FROM SensorReading sr WHERE sr.eventTimestamp >= :since ORDER BY sr.eventTimestamp DESC")
    List<SensorReading> findRecentReadings(@Param("since") LocalDateTime since);
    
    @Query("SELECT DISTINCT sr.sensorId FROM SensorReading sr")
    List<String> findAllSensorIds();
    
    @Query("SELECT sr FROM SensorReading sr WHERE sr.sensorId IN " +
           "(SELECT sr2.sensorId FROM SensorReading sr2 WHERE sr2.sensorId = sr.sensorId " +
           "ORDER BY sr2.eventTimestamp DESC LIMIT 1) ORDER BY sr.eventTimestamp DESC")
    List<SensorReading> findLatestReadingsPerSensor();
}