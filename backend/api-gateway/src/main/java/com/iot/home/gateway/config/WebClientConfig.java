package com.iot.home.gateway.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
public class WebClientConfig {
    
    @Value("${services.sensor-readings.url}")
    private String sensorReadingsUrl;
    
    @Value("${services.sensor-alerts.url}")
    private String sensorAlertsUrl;
    
    private HttpClient createHttpClient() {
        return HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 10000)
                .responseTimeout(Duration.ofMinutes(30))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(30, TimeUnit.MINUTES))
                        .addHandlerLast(new WriteTimeoutHandler(30, TimeUnit.SECONDS)));
    }
    
    @Bean
    public WebClient sensorReadingsClient() {
        return WebClient.builder()
                .baseUrl(sensorReadingsUrl)
                .clientConnector(new ReactorClientHttpConnector(createHttpClient()))
                .build();
    }
    
    @Bean
    public WebClient sensorAlertsClient() {
        return WebClient.builder()
                .baseUrl(sensorAlertsUrl)
                .clientConnector(new ReactorClientHttpConnector(createHttpClient()))
                .build();
    }
}
