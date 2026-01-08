package com.iot.home.readings.repository;

import com.iot.home.readings.entity.SensorReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {
    
    @Query(value = "SELECT * FROM sensor_readings WHERE sensor_id = :sensorId ORDER BY event_timestamp DESC LIMIT 1", nativeQuery = true)
    Optional<SensorReading> findLatestBySensorId(@Param("sensorId") String sensorId);
    
    @Query(value = "SELECT * FROM sensor_readings WHERE room = :room AND type = :type ORDER BY event_timestamp DESC LIMIT 1", nativeQuery = true)
    Optional<SensorReading> findLatestByRoomAndType(@Param("room") String room, @Param("type") String type);
    
    List<SensorReading> findByRoomOrderByEventTimestampDesc(String room);
    
    @Query("SELECT sr FROM SensorReading sr WHERE sr.eventTimestamp >= :since ORDER BY sr.eventTimestamp DESC")
    List<SensorReading> findRecentReadings(@Param("since") Instant since);
    
    @Query(value = "SELECT DISTINCT ON (sensor_id) * FROM sensor_readings ORDER BY sensor_id, event_timestamp DESC", nativeQuery = true)
    List<SensorReading> findLatestReadingsPerSensor();
}
