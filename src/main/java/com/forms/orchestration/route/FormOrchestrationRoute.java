package com.forms.orchestration.route;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.forms.orchestration.processor.RequestValidationProcessor;
import com.forms.orchestration.processor.ResponseAggregatorProcessor;

import lombok.extern.slf4j.Slf4j;

/**
 * Main orchestration route that coordinates all sub-routes
 */
@Slf4j
@Component
public class FormOrchestrationRoute extends RouteBuilder {

    @Autowired
    private RequestValidationProcessor requestValidationProcessor;

    @Autowired
    private ResponseAggregatorProcessor responseAggregatorProcessor;

    @Override
    public void configure() throws Exception {
        onException(Exception.class)
                .log("Error in orchestration: ${exception.message}")
                .handled(true);

        // Main orchestration endpoint
        from("direct:orchestrateFormProcessing")
                .id("formOrchestrationRoute")
                .log("Starting form orchestration")
                .setProperty("startTime", method(this, "getCurrentTimeMillis"))
                .process(requestValidationProcessor)
                .to("direct:fetchCustomerPolicyData")
                .to("direct:fetchAvailableForms")
                .to("direct:evaluateApplicableForms")
                .to("direct:planFields")
                .to("direct:acquireFieldData")
                .to("direct:buildEcsPayload")
                .to("direct:submitToEcs")
                .process(responseAggregatorProcessor)
                .log("Form orchestration completed successfully");
    }
    
    /**
     * Get current time in milliseconds
     */
    public long getCurrentTimeMillis() {
        return System.currentTimeMillis();
    }
}
