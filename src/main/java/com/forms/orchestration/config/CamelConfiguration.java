package com.forms.orchestration.config;

import org.apache.camel.CamelContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Apache Camel routes and context
 */
@Configuration
public class CamelConfiguration {
    
    @Bean
    public CamelContext camelContext() throws Exception {
        CamelContext context = new org.apache.camel.spring.SpringCamelContext();
        return context;
    }
}
