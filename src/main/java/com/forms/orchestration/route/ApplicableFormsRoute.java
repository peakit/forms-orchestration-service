package com.forms.orchestration.route;

import com.forms.orchestration.processor.*;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

/**
 * Camel route for getting applicable forms orchestration
 * 
 * Flow:
 * 1. Extract rule operands from applicable rules
 * 2. Map rule operands to data dictionary approved names
 * 3. Acquire form metadata for fields
 * 4. Acquire field values
 * 5. Reverse map resolved data dictionary names back to rule operands
 * 6. Evaluate rules with field values to get applicable forms
 */
@Slf4j
@Component
public class ApplicableFormsRoute extends RouteBuilder {

    @Autowired
    private RuleOperandsExtractionProcessor ruleOperandsExtractionProcessor;

    @Autowired
    private OperandMappingProcessor operandMappingProcessor;

    @Autowired
    private FormMetadataAcquiritionProcessor formMetadataAcquiritionProcessor;

    @Autowired
    private FieldDataAcquisitionProcessor fieldDataAcquisitionProcessor;

    @Autowired
    private ResolvedOperandMappingProcessor resolvedOperandMappingProcessor;

    @Autowired
    private ApplicableFormsEvaluationProcessor applicableFormsEvaluationProcessor;

    @Override
    public void configure() throws Exception {
        onException(Exception.class)
                .log("Error in applicable forms orchestration: ${exception.message}")
                .handled(true);

        // Main applicable forms orchestration endpoint
        from("direct:getApplicableForms")
                .id("applicableFormsRoute")
                .log("Starting applicable forms orchestration")
                .setProperty("startTime", method(this, "getCurrentTimeMillis"))
                .setProperty("originalRequest", body())
                
                // Step 1: Extract rule operands
                .log("Step 1: Extracting rule operands")
                .process(ruleOperandsExtractionProcessor)
                .log("Rule operands extracted: ${exchangeProperty.ruleOperands}")
                
                // Step 2: Map operands to data dictionary names
                .log("Step 2: Mapping operands to data dictionary names")
                .process(operandMappingProcessor)
                .log("Operands mapped: ${exchangeProperty.mappedDataDictionary}")
                
                // Step 3: Acquire form metadata
                .log("Step 3: Acquiring form metadata")
                .process(formMetadataAcquiritionProcessor)
                .log("Form metadata acquired")
                
                // Step 4: Acquire field values
                .log("Step 4: Acquiring field values")
                .process(fieldDataAcquisitionProcessor)
                .log("Field values acquired: ${exchangeProperty.fieldValues}")

                // Step 5: Reverse map resolved data dictionary names to operands
                .log("Step 5: Reverse mapping resolved field names to operands")
                .process(resolvedOperandMappingProcessor)
                .log("Operand values prepared: ${exchangeProperty.operandValues}")
                
                // Step 6: Evaluate rules to get applicable forms
                .log("Step 6: Evaluating rules for applicable forms")
                .process(applicableFormsEvaluationProcessor)
                .log("Applicable forms determined: ${body}")
                
                .log("Applicable forms orchestration completed successfully");
    }

    /**
     * Get current time in milliseconds
     */
    public long getCurrentTimeMillis() {
        return System.currentTimeMillis();
    }
}
