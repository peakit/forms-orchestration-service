package com.forms.orchestration.route;

import com.forms.orchestration.client.RulesServiceProviderClient;
import com.forms.orchestration.dto.AggregatedFormData;
import com.forms.orchestration.dto.OrchestrationRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Route to evaluate rules and get applicable forms
 */
@Slf4j
@Component
public class RulesEvaluationRoute extends RouteBuilder {
    
    @Autowired
    private RulesServiceProviderClient rulesServiceClient;
    
    @Override
    public void configure() throws Exception {
        from("direct:evaluateApplicableForms")
            .id("rulesEvaluationRoute")
            .log("Evaluating rules to get applicable forms")
            .process((Exchange exchange) -> {
                AggregatedFormData aggregatedData = (AggregatedFormData) exchange.getProperty("aggregatedData");
                OrchestrationRequest request = (OrchestrationRequest) exchange.getProperty("originalRequest");
                
                try {
                    Set<String> applicableForms = rulesServiceClient.getApplicableForms(
                        request.getJurisdiction(),
                        request.getBindStage(),
                        request.getTenant(),
                        request.getLineOfBusiness(),
                        request.getContextData()
                    );
                    // if available forms is not empty then set applicable forms to the intersection of available and applicable forms
                    if (aggregatedData.getAvailableForms() != null && !aggregatedData.getAvailableForms().isEmpty())
                    {
                        applicableForms.retainAll(aggregatedData.getAvailableForms());
                    }
                    aggregatedData.setApplicableForms(applicableForms);
                    aggregatedData.setDistributeConfig(request.getDistributeConfig());
                    if (request.getPackageConfig() != null) {
                        aggregatedData.setPackageOrder(request.getPackageConfig().getFormOrder());
                    }
                    
                    log.info("Rules evaluation found {} applicable forms", applicableForms.size());
                } catch (Exception e) {
                    log.error("Error evaluating rules", e);
                    throw e;
                }
            });
    }
}
