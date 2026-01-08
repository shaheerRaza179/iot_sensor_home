package com.iot.home.gateway.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.Map;

@RestController
@Slf4j
public class StreamController {
    
    private final WebClient sensorReadingsClient;
    private final WebClient sensorAlertsClient;
    
    public StreamController(
            @Qualifier("sensorReadingsClient") WebClient sensorReadingsClient,
            @Qualifier("sensorAlertsClient") WebClient sensorAlertsClient) {
        this.sensorReadingsClient = sensorReadingsClient;
        this.sensorAlertsClient = sensorAlertsClient;
    }
    
    @GetMapping(value = "/stream/sensors", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> streamSensors() {
        log.info("Client connected to sensor stream");
        
        return sensorReadingsClient.get()
                .uri("/api/sensors/stream")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .retrieve()
                .bodyToFlux(String.class)
                .map(data -> ServerSentEvent.<String>builder()
                        .data(data)
                        .build())
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(2))
                        .filter(throwable -> !(throwable instanceof WebClientResponseException.NotFound))
                        .doBeforeRetry(signal -> log.warn("Retrying sensor stream connection, attempt: {}", signal.totalRetries() + 1)))
                .doOnSubscribe(s -> log.info("Subscribed to sensor stream"))
                .doOnCancel(() -> log.info("Client disconnected from sensor stream"))
                .doOnError(e -> log.error("Error in sensor stream: {}", e.getMessage()))
                .onErrorResume(e -> {
                    log.error("Sensor stream error, returning empty flux", e);
                    return Flux.empty();
                });
    }
    
    @GetMapping(value = "/stream/alerts", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> streamAlerts() {
        log.info("Client connected to alerts stream");
        
        return sensorAlertsClient.get()
                .uri("/api/alerts/stream")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .retrieve()
                .bodyToFlux(String.class)
                .map(data -> ServerSentEvent.<String>builder()
                        .data(data)
                        .build())
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(2))
                        .filter(throwable -> !(throwable instanceof WebClientResponseException.NotFound))
                        .doBeforeRetry(signal -> log.warn("Retrying alerts stream connection, attempt: {}", signal.totalRetries() + 1)))
                .doOnSubscribe(s -> log.info("Subscribed to alerts stream"))
                .doOnCancel(() -> log.info("Client disconnected from alerts stream"))
                .doOnError(e -> log.error("Error in alerts stream: {}", e.getMessage()))
                .onErrorResume(e -> {
                    log.error("Alerts stream error, returning empty flux", e);
                    return Flux.empty();
                });
    }
    
    @GetMapping("/api/sensors/latest")
    public Flux<Map<String, Object>> getLatestSensors() {
        return sensorReadingsClient.get()
                .uri("/api/sensors/latest")
                .retrieve()
                .bodyToFlux(new ParameterizedTypeReference<Map<String, Object>>() {});
    }
    
    @GetMapping("/api/alerts/latest")
    public Flux<Map<String, Object>> getLatestAlerts(@RequestParam(defaultValue = "50") int limit) {
        return sensorAlertsClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/alerts/latest")
                        .queryParam("limit", limit)
                        .build())
                .retrieve()
                .bodyToFlux(new ParameterizedTypeReference<Map<String, Object>>() {});
    }
    
    @GetMapping("/api/home-mode/current")
    public Flux<Map<String, Object>> getCurrentHomeMode() {
        return sensorAlertsClient.get()
                .uri("/api/home-mode/current")
                .retrieve()
                .bodyToFlux(new ParameterizedTypeReference<Map<String, Object>>() {});
    }
    
    @PostMapping("/api/home-mode/change")
    public Flux<Map<String, Object>> changeHomeMode(@RequestBody Map<String, String> request) {
        return sensorAlertsClient.post()
                .uri("/api/home-mode/change")
                .bodyValue(request)
                .retrieve()
                .bodyToFlux(new ParameterizedTypeReference<Map<String, Object>>() {});
    }
    
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "api-gateway");
    }
}
