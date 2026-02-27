package com.forms.orchestration.client;

import com.forms.orchestration.dto.ApiResponse;
import com.forms.orchestration.dto.FormMetadata;
import com.forms.orchestration.exception.FormMetadataException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * HTTP client for form-metadata-acquirer service
 */
@Slf4j
@Component
public class FormMetadataAcquirerClient {
    
    private final RestTemplate restTemplate;
    
    @Value("${services.form-metadata-acquirer.url:http://localhost:8081}")
    private String baseUrl;
    
    public FormMetadataAcquirerClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    /**
     * Fetch all available forms metadata
     */
    public List<String> getAllForms() {
        try {
            log.info("Fetching all forms from form-metadata-acquirer at: {}", baseUrl);
            String url = baseUrl + "/metadata/forms";
            
            ApiResponse<List<String>> response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<List<String>>>() {}
            ).getBody();
            
            if (response != null && response.isSuccess()) {
                log.info("Successfully fetched {} forms", response.getData().size());
                return response.getData();
            } else {
                throw new FormMetadataException("Failed to fetch forms: " + 
                    (response != null ? response.getMessage() : "Unknown error"));
            }
        } catch (RestClientException e) {
            log.error("Error fetching forms from form-metadata-acquirer", e);
            throw new FormMetadataException("Failed to fetch forms from form-metadata-acquirer", e);
        }
    }
    
    /**
     * Fetch metadata for a specific form
     */
    public FormMetadata getFormMetadata(String formId) {
        try {
            log.info("Fetching metadata for form: {} from {}", formId, baseUrl);
            String url = baseUrl + "/metadata/forms/" + formId;
            
            // The endpoint returns ECSArtifactDTO wrapped in ApiResponse
            ApiResponse<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<Map<String, Object>>>() {}
            ).getBody();
            
            if (response != null && response.isSuccess() && response.getData() != null) {
                log.info("Successfully fetched metadata for form: {}", formId);
                
                // Convert ECSArtifactDTO data to FormMetadata
                Map<String, Object> artifactData = response.getData();
                Map<String, Object> formDefinition = (Map<String, Object>) artifactData.get("formDefinition");
                Map<String, Object> dataDictionary = (Map<String, Object>) artifactData.get("dataDictionary");
                
                List<String> requiredFields = new java.util.ArrayList<>();
                List<String> optionalFields = new java.util.ArrayList<>();
                
                // Extract required fields from form definition
                if (formDefinition != null && formDefinition.get("requiredFields") != null) {
                    List<Map<String, Object>> reqFields = (List<Map<String, Object>>) formDefinition.get("requiredFields");
                    requiredFields = reqFields.stream()
                            .map(f -> (String) f.get("name"))
                            .collect(java.util.stream.Collectors.toList());
                }
                
                // Build FormMetadata
                return FormMetadata.builder()
                        .formId(formId)
                        .formName(formId)
                        .description(formDefinition != null ? (String) formDefinition.get("formDescription") : null)
                        .requiredFields(requiredFields)
                        .optionalFields(optionalFields)
                        .build();
            } else {
                throw new FormMetadataException("Failed to fetch metadata for form: " + formId);
            }
        } catch (RestClientException e) {
            log.error("Error fetching form metadata for formId: {}", formId, e);
            throw new FormMetadataException("Failed to fetch form metadata for " + formId, e);
        }
    }
    
    /**
     * Fetch forms applicable to a jurisdiction
     */
    public List<FormMetadata> getFormsByJurisdiction(String jurisdiction) {
        try {
            log.info("Fetching forms for jurisdiction: {} from {}", jurisdiction, baseUrl);
            String url = baseUrl + "/metadata/forms/jurisdiction/" + jurisdiction;
            
            ApiResponse<List<FormMetadata>> response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<List<FormMetadata>>>() {}
            ).getBody();
            
            if (response != null && response.isSuccess()) {
                log.info("Successfully fetched {} forms for jurisdiction: {}", 
                    response.getData().size(), jurisdiction);
                return response.getData();
            } else {
                throw new FormMetadataException("Failed to fetch forms for jurisdiction: " + jurisdiction);
            }
        } catch (RestClientException e) {
            log.error("Error fetching forms for jurisdiction: {}", jurisdiction, e);
            throw new FormMetadataException("Failed to fetch forms for jurisdiction: " + jurisdiction, e);
        }
    }
}
