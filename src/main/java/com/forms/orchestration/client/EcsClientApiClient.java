package com.forms.orchestration.client;

import java.util.Map;
import com.forms.orchestration.dto.ApiResponse;
import com.forms.orchestration.dto.EcsPayload;
import com.forms.orchestration.exception.EcsIntegrationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * HTTP client for ECS-client-api service (separate independently deployed service)
 * 
 * This client communicates with the ECS-client-api service, which is responsible for:
 * 1. Receiving the aggregated ECS payload from orchestration service
 * 2. Calling ECS-request-builder service to finalize the payload structure
 * 3. Making a mock/actual call to PubAPI for forms generation
 * 4. Returning the generation request ID and status
 * 
 * Architecture:
 * Orchestration Service → EcsClientApiClient → ECS-client-api (8093)
 *                                                   ↓
 *                                          ECS-request-builder (separate service)
 *                                                   ↓
 *                                                PubAPI
 */
@Slf4j
@Component
public class EcsClientApiClient {
    
    private final RestTemplate restTemplate;
    
    @Value("${services.ecs-client-api.url:http://localhost:8093}")
    private String baseUrl;
    
    public EcsClientApiClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    /**
     * Send ECS payload to generate forms via PubAPI
     * This will call the ECS-request-builder service to build the final payload
     * and then send to PubAPI (mocked within ECS-client-api)
     */
    public Map<String, Object> submitFormsGeneration(EcsPayload ecsPayload) {
        try {
            log.info("Submitting ECS payload for forms generation with {} forms", 
                ecsPayload.getForms() != null ? ecsPayload.getForms().size() : 0);
            
            String url = baseUrl + "/api/ecs/submit";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<EcsPayload> request = new HttpEntity<>(ecsPayload, headers);
            
            ApiResponse<java.util.Map<String, Object>> response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<ApiResponse<java.util.Map<String, Object>>>() {}
            ).getBody();
            
            if (response != null && response.isSuccess() && response.getData() != null) {
                log.info("Successfully submitted forms for generation, requestId: {}", 
                    response.getData().get("requestId"));
                return response.getData();
            } else {
                throw new EcsIntegrationException("Failed to submit forms for generation: " + 
                    (response != null ? response.getMessage() : "Unknown error"));
            }
        } catch (RestClientException e) {
            log.error("Error submitting forms to ECS-client-api", e);
            throw new EcsIntegrationException("Failed to submit forms for generation", e);
        }
    }
    
    /**
     * Get the status of a previously submitted forms generation request
     */
    public java.util.Map<String, Object> getGenerationStatus(String requestId) {
        try {
            log.info("Getting generation status for requestId: {}", requestId);
            
            String url = baseUrl + "/api/ecs/status/" + requestId;
            
            ApiResponse<java.util.Map<String, Object>> response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<java.util.Map<String, Object>>>() {}
            ).getBody();
            
            if (response != null && response.isSuccess() && response.getData() != null) {
                log.info("Successfully retrieved generation status for requestId: {}", requestId);
                return response.getData();
            } else {
                throw new EcsIntegrationException("Failed to get generation status for requestId: " + requestId);
            }
        } catch (RestClientException e) {
            log.error("Error getting generation status from ECS-client-api", e);
            throw new EcsIntegrationException("Failed to get generation status", e);
        }
    }
}
