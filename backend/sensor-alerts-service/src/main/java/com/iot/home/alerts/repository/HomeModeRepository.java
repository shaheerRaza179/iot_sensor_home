package com.iot.home.alerts.repository;

import com.iot.home.alerts.entity.HomeMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HomeModeRepository extends JpaRepository<HomeMode, Integer> {
    
    @Query(value = "SELECT * FROM home_mode ORDER BY updated_at DESC LIMIT 1", nativeQuery = true)
    Optional<HomeMode> findCurrentMode();
    
    // Find by ID 1 (single row approach)
    default Optional<HomeMode> findSingleMode() {
        return findById(1);
    }
}
