package com.forms.orchestration.route;

import com.forms.orchestration.client.FieldPlannerServiceClient;
import com.forms.orchestration.dto.AggregatedFormData;
import com.forms.orchestration.dto.OrchestrationRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Route to plan fields for applicable forms
 */
@Slf4j
@Component
public class FieldPlanningRoute extends RouteBuilder {
    
    @Autowired
    private FieldPlannerServiceClient fieldPlannerClient;
    
    @Override
    public void configure() throws Exception {
        from("direct:planFields")
            .id("fieldPlanningRoute")
            .log("Planning fields for applicable forms")
            .process((Exchange exchange) -> {
                AggregatedFormData aggregatedData = (AggregatedFormData) exchange.getProperty("aggregatedData");
                
                try {
                    if (aggregatedData.getApplicableForms() != null && !aggregatedData.getApplicableForms().isEmpty()) {
                        // Plan fields for applicable forms
                        Map<String, Map<String, Object>> planningData = fieldPlannerClient.getPlanningDetails(
                            aggregatedData.getApplicableForms()
                        );
                        
                        aggregatedData.setPlanningData(planningData);
                        log.info("Field planning completed for {} forms", planningData.size());
                    }
                } catch (Exception e) {
                    log.error("Error in field planning", e);
                    throw e;
                }
            });
    }
}
