package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * OrchestrationRequest is the entry point for the forms orchestration service.
 * Client sends this request to initiate the forms processing flow.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrchestrationRequest {
    private String jurisdiction;
    private String bindStage;
    private String tenant;
    private String lineOfBusiness;
    private String policyNumber;
    private String customerId;
    
    /**
     * Context data containing customer information, policy details, etc.
     */
    private Map<String, Object> contextData;
    
    /**
     * Distribution settings - how the forms should be delivered
     */
    private DistributeConfig distributeConfig;
    
    /**
     * Package settings - order of forms in final artifact
     */
    private PackageConfig packageConfig;
}
