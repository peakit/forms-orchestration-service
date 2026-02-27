package com.forms.orchestration.processor;

import com.forms.orchestration.client.RulesServiceProviderClient;
import com.forms.orchestration.dto.ApplicableFormsResponse;
import com.forms.orchestration.dto.GetApplicableFormsRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Processor to evaluate rules and get applicable forms
 * Uses the field values acquired to determine which forms are applicable
 */
@Slf4j
@Component
public class ApplicableFormsEvaluationProcessor implements Processor {

    @Autowired
    private RulesServiceProviderClient rulesServiceProviderClient;

    @Override
    public void process(Exchange exchange) throws Exception {
        log.info("Processing applicable forms evaluation");

        GetApplicableFormsRequest request = exchange.getProperty("originalRequest", GetApplicableFormsRequest.class);
        @SuppressWarnings("unchecked")
        Map<String, Object> fieldValues = exchange.getProperty("fieldValues", Map.class);

        try {
            if (fieldValues == null || fieldValues.isEmpty()) {
                // If no field values, use empty context for evaluation
                fieldValues = new HashMap<>();
            }

            // Build context data including field values
            Map<String, Object> contextData = buildContextData(fieldValues);

            log.info("Evaluating rules with {} context variables", contextData.size());

            // Call rules service provider to evaluate rules
            Set<String> applicableForms = rulesServiceProviderClient.getApplicableForms(
                    request.getJurisdiction(),
                    request.getBindStage(),
                    request.getTenant(),
                    request.getLineOfBusiness(),
                    contextData
            );

            log.info("Evaluation completed. Found {} applicable forms", applicableForms.size());

            // Build response
            ApplicableFormsResponse response = ApplicableFormsResponse.builder()
                    .applicableForms(new ArrayList<>(applicableForms))
                    .formsCount(applicableForms.size())
                    .message("Successfully determined applicable forms")
                    .metadata(buildMetadata(contextData.size(), applicableForms.size()))
                    .build();

            // Store the result in the exchange
            exchange.setProperty("applicableForms", response);
            exchange.getIn().setBody(response);

        } catch (Exception e) {
            log.error("Error evaluating applicable forms", e);
            throw new RuntimeException("Failed to evaluate applicable forms: " + e.getMessage(), e);
        }
    }

    /**
     * Build context data from field values
     */
    private Map<String, Object> buildContextData(Map<String, Object> fieldValues) {
        Map<String, Object> contextData = new HashMap<>(fieldValues);
        if (contextData.isEmpty()) {
            // Ensure we have at least an empty map for rule evaluation
            contextData.put("_root", new HashMap<>());
        }
        return contextData;
    }

    /**
     * Build metadata object
     */
    private Map<String, Object> buildMetadata(int fieldCount, int formsCount) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("evaluatedFields", fieldCount);
        metadata.put("applicableFormsFound", formsCount);
        metadata.put("evaluationType", "rule-based");
        metadata.put("timestamp", System.currentTimeMillis());
        return metadata;
    }
}
