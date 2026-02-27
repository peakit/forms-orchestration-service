package com.forms.orchestration.processor;

import com.forms.orchestration.dto.AggregatedFormData;
import com.forms.orchestration.dto.EcsPayload;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Processor to build ECS payload from aggregated data
 */
@Slf4j
@Component
public class EcsPayloadBuilderProcessor implements Processor {
    
    @Override
    public void process(Exchange exchange) throws Exception {
        AggregatedFormData aggregatedData = (AggregatedFormData) exchange.getProperty("aggregatedData");
        
        log.info("Building ECS payload for orchestrationId: {}", aggregatedData.getOrchestrationId());
        
        // Build forms map from field data
        Map<String, Map<String, Object>> formsMap = new HashMap<>();
        
        if (aggregatedData.getApplicableForms() != null) {
            for (String formId : aggregatedData.getApplicableForms()) {
                Map<String, Object> fieldValues = aggregatedData.getFieldData().get(formId);
                if (fieldValues != null) {
                    formsMap.put(formId, fieldValues);
                }
            }
        }
        
        // Determine package order - use from request or sort alphabetically
        List<String> packageOrder = aggregatedData.getPackageOrder() != null ? 
                aggregatedData.getPackageOrder() : 
                aggregatedData.getApplicableForms().stream().sorted().collect(Collectors.toList());
        
        // Build ECS payload
        EcsPayload ecsPayload = EcsPayload.builder()
                .orchestrationId(aggregatedData.getOrchestrationId())
                .forms(formsMap)
                .distribute(aggregatedData.getDistributeConfig())
                .packageOrder(packageOrder)
                .build();
        
        exchange.setProperty("ecsPayload", ecsPayload);
        exchange.getIn().setBody(ecsPayload);
        
        log.info("ECS payload built successfully with {} forms", formsMap.size());
    }
}
