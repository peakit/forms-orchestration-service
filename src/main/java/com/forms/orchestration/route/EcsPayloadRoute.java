package com.forms.orchestration.route;

import com.forms.orchestration.processor.EcsPayloadBuilderProcessor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Route to build ECS payload from aggregated data
 */
@Slf4j
@Component
public class EcsPayloadRoute extends RouteBuilder {
    
    @Autowired
    private EcsPayloadBuilderProcessor ecsPayloadBuilder;
    
    @Override
    public void configure() throws Exception {
        from("direct:buildEcsPayload")
            .id("ecsPayloadRoute")
            .log("Building ECS payload")
            .process(ecsPayloadBuilder)
            .log("ECS payload built successfully");
    }
}
