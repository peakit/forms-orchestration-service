package com.forms.orchestration.client;

import com.forms.orchestration.dto.FieldAcquisitionResponse;
import com.forms.orchestration.dto.FieldInfo;
import com.forms.orchestration.exception.OrchestrationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HTTP client for field-acquirer-service
 */
@Slf4j
@Component
public class FieldAcquirerServiceClient {
    
    private final RestTemplate restTemplate;
    
    @Value("${services.field-acquirer-service.url:http://localhost:8084}")
    private String baseUrl;
    
    public FieldAcquirerServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    /**
     * Acquire fields with name, resKey, and domain
     */
    public FieldAcquisitionResponse acquireFields(List<FieldInfo> fields) {
        try {
            log.info("Acquiring {} fields from field-acquirer-service", fields.size());
            
            String url = baseUrl + "/acquire/fields";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("fields", fields);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            FieldAcquisitionResponse response = restTemplate.postForObject(url, request, FieldAcquisitionResponse.class);
            
            if (response != null) {
                log.info("Successfully acquired fields: {}", response.getMessage());
                return response;
            }
            
            throw new OrchestrationException("Failed to acquire fields: No response from field-acquirer service");
        } catch (RestClientException e) {
            log.error("Error acquiring fields from field-acquirer-service", e);
            throw new OrchestrationException("Failed to acquire fields", e);
        }
    }
}

