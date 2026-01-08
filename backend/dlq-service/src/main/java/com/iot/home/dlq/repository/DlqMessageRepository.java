package com.iot.home.dlq.repository;

import com.iot.home.dlq.entity.DlqMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DlqMessageRepository extends JpaRepository<DlqMessage, Long> {
    
    List<DlqMessage> findByStatusOrderByCreatedAtAsc(String status);
    
    List<DlqMessage> findByStatusAndRetryCountLessThanOrderByCreatedAtAsc(String status, int maxRetries);
    
    long countByStatus(String status);
}
