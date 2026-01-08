package com.iot.home.dlq.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "dlq_messages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DlqMessage {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "original_topic", nullable = false, length = 100)
    private String originalTopic;
    
    @Column(name = "message_key", length = 255)
    private String messageKey;
    
    @Column(name = "message_value", columnDefinition = "TEXT")
    private String messageValue;
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    @Column(name = "error_class", length = 255)
    private String errorClass;
    
    @Column(name = "stack_trace", columnDefinition = "TEXT")
    private String stackTrace;
    
    @Column(name = "retry_count")
    private Integer retryCount = 0;
    
    @Column(length = 20)
    private String status = "PENDING";
    
    @Column(name = "created_at")
    private Instant createdAt;
    
    @Column(name = "processed_at")
    private Instant processedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
