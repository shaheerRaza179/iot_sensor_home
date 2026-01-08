package com.iot.home.dlq.controller;

import com.iot.home.dlq.entity.DlqMessage;
import com.iot.home.dlq.repository.DlqMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dlq")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DlqController {
    
    private final DlqMessageRepository repository;
    
    @GetMapping("/messages")
    public List<DlqMessage> getAllMessages(@RequestParam(defaultValue = "PENDING") String status) {
        return repository.findByStatusOrderByCreatedAtAsc(status);
    }
    
    @GetMapping("/stats")
    public Map<String, Long> getStats() {
        return Map.of(
                "pending", repository.countByStatus("PENDING"),
                "processed", repository.countByStatus("PROCESSED"),
                "failed", repository.countByStatus("FAILED")
        );
    }
}
