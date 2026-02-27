package com.forms.orchestration.route;

import com.forms.orchestration.processor.CustomerPolicyDataProcessor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Route to fetch basic customer and policy data using field-acquirer service
 */
@Slf4j
@Component
public class CustomerPolicyDataRoute extends RouteBuilder {

    @Autowired
    private CustomerPolicyDataProcessor customerPolicyDataProcessor;

    @Override
    public void configure() throws Exception {
        from("direct:fetchCustomerPolicyData")
                .id("customerPolicyDataRoute")
                .log("Fetching basic customer and policy data")
                .process(customerPolicyDataProcessor)
                .log("Customer and policy data fetched successfully");
    }
}
