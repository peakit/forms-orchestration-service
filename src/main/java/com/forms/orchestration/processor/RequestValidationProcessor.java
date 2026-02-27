package com.forms.orchestration.processor;

import com.forms.orchestration.dto.AggregatedFormData;
import com.forms.orchestration.dto.OrchestrationRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Processor to validate orchestration request
 */
@Slf4j
@Component
public class RequestValidationProcessor implements Processor {
    
    @Override
    public void process(Exchange exchange) throws Exception {
        OrchestrationRequest request = exchange.getIn().getBody(OrchestrationRequest.class);
        
        log.info("Validating orchestration request");
        
        if (request == null) {
            throw new IllegalArgumentException("OrchestrationRequest cannot be null");
        }
        
        if (request.getJurisdiction() == null || request.getJurisdiction().isEmpty()) {
            throw new IllegalArgumentException("Jurisdiction is required");
        }
        
        if (request.getBindStage() == null || request.getBindStage().isEmpty()) {
            throw new IllegalArgumentException("BindStage is required");
        }
        
        if (request.getTenant() == null || request.getTenant().isEmpty()) {
            throw new IllegalArgumentException("Tenant is required");
        }
        
        // Initialize aggregated data with orchestration ID
        AggregatedFormData aggregatedData = AggregatedFormData.builder()
                .orchestrationId(UUID.randomUUID().toString())
                .status("INITIATED")
                .build();
        
        // Store in exchange
        exchange.setProperty("aggregatedData", aggregatedData);
        exchange.setProperty("originalRequest", request);
        
        log.info("Request validation successful, orchestrationId: {}", aggregatedData.getOrchestrationId());
    }
}
