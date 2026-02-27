package com.forms.orchestration.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration for HTTP clients
 */
@Configuration
public class ServiceClientsConfiguration {
    
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(java.time.Duration.ofMinutes(30))
                .setReadTimeout(java.time.Duration.ofMinutes(30))
                .build();
    }
}
