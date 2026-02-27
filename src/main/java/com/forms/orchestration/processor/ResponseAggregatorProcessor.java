package com.forms.orchestration.processor;

import com.forms.orchestration.dto.AggregatedFormData;
import com.forms.orchestration.dto.OrchestrationResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Processor to aggregate all responses and build final orchestration response
 */
@Slf4j
@Component
public class ResponseAggregatorProcessor implements Processor {
    
    @Override
    public void process(Exchange exchange) throws Exception {
        AggregatedFormData aggregatedData = (AggregatedFormData) exchange.getProperty("aggregatedData");
        Long startTime = (Long) exchange.getProperty("startTime");
        
        log.info("Aggregating responses for orchestrationId: {}", aggregatedData.getOrchestrationId());
        
        long processingTimeMs = System.currentTimeMillis() - startTime;
        
        OrchestrationResponse response = OrchestrationResponse.builder()
                .orchestrationId(aggregatedData.getOrchestrationId())
                .status("COMPLETED")
                .applicableForms(aggregatedData.getApplicableForms() != null ? 
                    aggregatedData.getApplicableForms().stream().toList() : null)
                .formDetails(null) // Could add detailed form information here
                .ecsPayload((com.forms.orchestration.dto.EcsPayload) exchange.getProperty("ecsPayload"))
                .message("Forms orchestration completed successfully")
                .timestamp(LocalDateTime.now())
                .processingTimeMs(processingTimeMs)
                .errors(aggregatedData.getErrors())
                .build();
        
        exchange.getIn().setBody(response);
        
        log.info("Orchestration response built, processing took {} ms", processingTimeMs);
    }
}
