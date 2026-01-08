package com.iot.home.dlq.consumer;

import com.iot.home.dlq.entity.DlqMessage;
import com.iot.home.dlq.repository.DlqMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DlqConsumer {
    
    private final DlqMessageRepository repository;
    
    @KafkaListener(topics = "iot-sensor-dlq", groupId = "dlq-consumer-group")
    public void consumeDlqMessage(ConsumerRecord<String, String> record) {
        log.warn("Received DLQ message from topic: {}, key: {}", record.topic(), record.key());
        
        DlqMessage dlqMessage = DlqMessage.builder()
                .originalTopic("iot-sensor-readings")
                .messageKey(record.key())
                .messageValue(record.value())
                .errorMessage("Message sent to DLQ")
                .status("PENDING")
                .retryCount(0)
                .build();
        
        repository.save(dlqMessage);
        log.info("DLQ message saved with id: {}", dlqMessage.getId());
    }
}
