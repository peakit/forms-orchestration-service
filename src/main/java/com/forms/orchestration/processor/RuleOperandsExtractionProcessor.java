package com.forms.orchestration.processor;

import com.forms.orchestration.client.RulesServiceProviderClient;
import com.forms.orchestration.dto.GetApplicableFormsRequest;
import com.forms.orchestration.dto.RuleOperandsResponse;
import com.forms.orchestration.dto.ExtractedRuleOperandsResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Processor to extract rule operands for a given context
 * Calls rules-service-provider to get applicable rules and extract their operands
 */
@Slf4j
@Component
public class RuleOperandsExtractionProcessor implements Processor {

    @Autowired
    private RulesServiceProviderClient rulesServiceProviderClient;

    @Override
    public void process(Exchange exchange) throws Exception {
        log.info("Processing rule operands extraction");

        GetApplicableFormsRequest request = exchange.getProperty("originalRequest", GetApplicableFormsRequest.class);

        try {
            // Extract rule operands for the given context
            ExtractedRuleOperandsResponse extendedResponse = rulesServiceProviderClient.extractRuleOperands(
                    request.getJurisdiction(),
                    request.getBindStage(),
                    request.getTenant(),
                    request.getLineOfBusiness()
            );

            // Convert to internal DTO
            RuleOperandsResponse response = RuleOperandsResponse.builder()
                    .operands(extendedResponse.getOperands())
                    .rulesCount(extendedResponse.getRulesCount())
                    .message(extendedResponse.getMessage())
                    .build();

            log.info("Extracted {} operands from {} rules",
                    response.getOperands().size(),
                    response.getRulesCount());

            // Store the result in the exchange
            exchange.setProperty("ruleOperands", response);
            exchange.getIn().setBody(response);

        } catch (Exception e) {
            log.error("Error extracting rule operands", e);
            throw new RuntimeException("Failed to extract rule operands: " + e.getMessage(), e);
        }
    }
}
