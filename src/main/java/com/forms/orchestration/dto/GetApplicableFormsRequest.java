package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request to get applicable forms based on line of business, jurisdiction,
 * bind stage, tenant, policy ID, and customer ID.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetApplicableFormsRequest {
    
    /**
     * Line of business (e.g., Auto, Property, Life)
     */
    private String lineOfBusiness;
    
    /**
     * Geographic jurisdiction (e.g., NY, NJ, Indiana)
     */
    private String jurisdiction;
    
    /**
     * Bind stage in policy lifecycle (e.g., Pre-Bind, Post-Bind)
     */
    private String bindStage;
    
    /**
     * Organization/Tenant (e.g., LM, Safeco)
     */
    private String tenant;
    
    /**
     * Policy ID for field value retrieval
     */
    private String policyId;
    
    /**
     * Customer ID for field value retrieval
     */
    private String customerId;
}
