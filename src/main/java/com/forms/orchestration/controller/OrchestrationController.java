package com.forms.orchestration.controller;

import com.forms.orchestration.dto.OrchestrationRequest;
import com.forms.orchestration.dto.OrchestrationResponse;
import com.forms.orchestration.dto.GetApplicableFormsRequest;
import com.forms.orchestration.dto.ApplicableFormsResponse;
import com.forms.orchestration.exception.OrchestrationException;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.CamelContext;
import org.apache.camel.ProducerTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for orchestration service
 * Entry point for clients to initiate forms processing
 */
@Slf4j
@RestController
@RequestMapping("/api/orchestration")
public class OrchestrationController {

    @Autowired
    private CamelContext camelContext;

    /**
     * Get applicable forms for a line of business, jurisdiction, bind stage, and
     * tenant
     * 
     * This endpoint:
     * 1. Extracts rule operands from applicable rules
     * 2. Maps rule operands to data dictionary approved names
     * 3. Acquires form metadata for the fields
     * 4. Acquires field values using policy and customer ID
     * 5. Evaluates rules with field values to determine applicable forms
     * 
     * @param request Request containing lineOfBusiness, jurisdiction, bindStage,
     *                tenant, policyId, customerId
     * @return Response containing list of applicable forms
     */
    @PostMapping("/applicable-forms")
    public ResponseEntity<?> getApplicableForms(@RequestBody GetApplicableFormsRequest request) {
        try {
            log.info(
                    "Received applicable forms request for lineOfBusiness: {}, jurisdiction: {}, bindStage: {}, tenant: {}",
                    request.getLineOfBusiness(), request.getJurisdiction(), request.getBindStage(),
                    request.getTenant());

            // Validate request
            validateGetApplicableFormsRequest(request);

            ProducerTemplate producerTemplate = camelContext.createProducerTemplate();
            ApplicableFormsResponse response = producerTemplate.requestBody(
                    "direct:getApplicableForms",
                    request,
                    ApplicableFormsResponse.class);

            log.info("Applicable forms determination completed successfully. Found {} forms",
                    response.getFormsCount());

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Validation Error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error determining applicable forms", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal Server Error", e.getMessage()));
        }
    }

    /**
     * Initiate forms orchestration process
     * Client sends request with jurisdiction, bindStage, tenant, context data
     * Returns orchestration ID and applicable forms list
     */
    @PostMapping("/process")
    public ResponseEntity<?> processFormsOrchestration(@RequestBody OrchestrationRequest request) {
        try {
            log.info("Received orchestration request for jurisdiction: {}, bindStage: {}",
                    request.getJurisdiction(), request.getBindStage());

            ProducerTemplate producerTemplate = camelContext.createProducerTemplate();
            OrchestrationResponse response = producerTemplate.requestBody(
                    "direct:orchestrateFormProcessing",
                    request,
                    OrchestrationResponse.class);

            log.info("Orchestration completed successfully, orchestrationId: {}",
                    response.getOrchestrationId());

            return ResponseEntity.ok(response);
        } catch (OrchestrationException e) {
            log.error("Orchestration error: {}", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Orchestration Error", e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error during orchestration", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal Server Error", e.getMessage()));
        }
    }

    /**
     * Get orchestration status by ID
     */
    @GetMapping("/status/{orchestrationId}")
    public ResponseEntity<?> getOrchestrationStatus(@PathVariable String orchestrationId) {
        try {
            log.info("Getting orchestration status for id: {}", orchestrationId);
            // In production, this would fetch from a database
            // For now, return a placeholder response
            return ResponseEntity.ok(new StatusResponse("COMPLETED", "Orchestration completed"));
        } catch (Exception e) {
            log.error("Error getting orchestration status", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal Server Error", e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Forms Orchestration Service is healthy");
    }

    /**
     * Validate the GetApplicableFormsRequest
     */
    private void validateGetApplicableFormsRequest(GetApplicableFormsRequest request) {
        StringBuilder errors = new StringBuilder();

        if (request.getLineOfBusiness() == null || request.getLineOfBusiness().isBlank()) {
            errors.append("Line of Business is required. ");
        }
        if (request.getJurisdiction() == null || request.getJurisdiction().isBlank()) {
            errors.append("Jurisdiction is required. ");
        }
        if (request.getBindStage() == null || request.getBindStage().isBlank()) {
            errors.append("Bind Stage is required. ");
        }
        if (request.getTenant() == null || request.getTenant().isBlank()) {
            errors.append("Tenant is required. ");
        }
        if (request.getPolicyId() == null || request.getPolicyId().isBlank()) {
            errors.append("Policy ID is required. ");
        }
        if (request.getCustomerId() == null || request.getCustomerId().isBlank()) {
            errors.append("Customer ID is required. ");
        }

        if (errors.length() > 0) {
            throw new IllegalArgumentException(errors.toString().trim());
        }
    }

    /**
     * Inner class for error responses
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class ErrorResponse {
        private String error;
        private String message;
    }

    /**
     * Inner class for status responses
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class StatusResponse {
        private String status;
        private String message;
    }
}
