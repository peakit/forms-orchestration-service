package com.forms.orchestration.route;

import java.util.HashSet;
import java.util.List;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.forms.orchestration.client.FormMetadataAcquirerClient;
import com.forms.orchestration.dto.AggregatedFormData;

import lombok.extern.slf4j.Slf4j;

/**
 * Route to fetch form metadata from form-metadata-acquirer service
 */
@Slf4j
@Component
public class FormMetadataRoute extends RouteBuilder {

    @Autowired
    private FormMetadataAcquirerClient formMetadataClient;

    @Override
    public void configure() throws Exception {
        from("direct:fetchAvailableForms")
            .id("fetchAvailableFormsRoute")
            .log("Fetching available forms")
                .process((Exchange exchange) -> {
                    AggregatedFormData aggregatedData = (AggregatedFormData) exchange.getProperty("aggregatedData");

                    try {
                        List<String> forms = formMetadataClient.getAllForms();
                        aggregatedData.setAvailableForms(new HashSet<>(forms));
                        log.info("Fetched {} available forms", forms.size());
                    } catch (Exception e) {
                        log.error("Error fetching available forms", e);
                        throw e;
                    }
                });
    }
}
