package com.iot.home.dlq.service;

import com.iot.home.dlq.entity.DlqMessage;
import com.iot.home.dlq.repository.DlqMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DlqRetryService {
    
    private final DlqMessageRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    
    @Value("${dlq.retry.max-attempts:3}")
    private int maxRetryAttempts;
    
    @Scheduled(fixedDelayString = "${dlq.retry.delay-ms:60000}")
    public void retryFailedMessages() {
        List<DlqMessage> pendingMessages = repository
                .findByStatusAndRetryCountLessThanOrderByCreatedAtAsc("PENDING", maxRetryAttempts);
        
        for (DlqMessage message : pendingMessages) {
            try {
                log.info("Retrying DLQ message id: {}, attempt: {}", message.getId(), message.getRetryCount() + 1);
                
                kafkaTemplate.send(message.getOriginalTopic(), message.getMessageKey(), message.getMessageValue())
                        .whenComplete((result, ex) -> {
                            if (ex == null) {
                                message.setStatus("PROCESSED");
                                message.setProcessedAt(Instant.now());
                                log.info("Successfully reprocessed DLQ message id: {}", message.getId());
                            } else {
                                message.setRetryCount(message.getRetryCount() + 1);
                                message.setErrorMessage(ex.getMessage());
                                if (message.getRetryCount() >= maxRetryAttempts) {
                                    message.setStatus("FAILED");
                                    log.error("DLQ message id: {} exceeded max retries", message.getId());
                                }
                            }
                            repository.save(message);
                        });
                
            } catch (Exception e) {
                log.error("Error retrying DLQ message id: {}", message.getId(), e);
                message.setRetryCount(message.getRetryCount() + 1);
                message.setErrorMessage(e.getMessage());
                if (message.getRetryCount() >= maxRetryAttempts) {
                    message.setStatus("FAILED");
                }
                repository.save(message);
            }
        }
    }
}
