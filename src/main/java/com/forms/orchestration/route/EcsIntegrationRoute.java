package com.forms.orchestration.route;

import com.forms.orchestration.client.EcsClientApiClient;
import com.forms.orchestration.dto.EcsPayload;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Route to submit ECS payload to ECS-client-api service (separate, independently deployed service)
 * 
 * Architecture:
 * - This route calls the ecs-client-api service running on port 8093
 * - ecs-client-api is a SEPARATE microservice, not packaged within this orchestration service
 * - ecs-client-api internally orchestrates with ecs-request-builder (also a separate service)
 * - This route only handles the direct call to ecs-client-api; it does not directly call ecs-request-builder
 * 
 * Flow:
 * 1. Orchestration service → calls ecs-client-api (via HTTP)
 * 2. ecs-client-api → calls ecs-request-builder internally
 * 3. ecs-request-builder → builds final payload and calls PubAPI
 * 4. ecs-client-api → returns result to orchestration service
 */
@Slf4j
@Component
public class EcsIntegrationRoute extends RouteBuilder {
    
    @Autowired
    private EcsClientApiClient ecsClientApiClient;
    
    @Override
    public void configure() throws Exception {
        from("direct:submitToEcs")
            .id("ecsIntegrationRoute")
            .log("Submitting to ECS client API")
            .process((Exchange exchange) -> {
                EcsPayload ecsPayload = exchange.getIn().getBody(EcsPayload.class);
                
                try {
                    Map<String, Object> result = ecsClientApiClient.submitFormsGeneration(ecsPayload);
                    exchange.setProperty("ecsResult", result);
                    log.info("Successfully submitted to ECS client API, requestId: {}", 
                        result.get("requestId"));
                } catch (Exception e) {
                    log.error("Error submitting to ECS client API", e);
                    throw e;
                }
            });
    }
}
