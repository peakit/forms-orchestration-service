package com.forms.orchestration.client;

import com.forms.orchestration.dto.ApiResponse;
import com.forms.orchestration.exception.FieldPlanningException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * HTTP client for field-planner-service
 */
@Slf4j
@Component
public class FieldPlannerServiceClient {
    
    private final RestTemplate restTemplate;
    
    @Value("${services.field-planner-service.url:http://localhost:8092}")
    private String baseUrl;
    
    public FieldPlannerServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    /**
     * Get field details/plan for a set of forms
     */
    public Map<String, Map<String, Object>> getPlanningDetails(Set<String> formIds) {
        try {
            log.info("Getting field planning details for {} forms", formIds.size());
            
            String url = baseUrl + "/field-plan/plan";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("formNames", formIds);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            ApiResponse<Map<String, Map<String, Object>>> response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<ApiResponse<Map<String, Map<String, Object>>>>() {}
            ).getBody();
            
            if (response != null && response.isSuccess() && response.getData() != null) {
                log.info("Successfully retrieved planning details for {} forms", response.getData().size());
                return response.getData();
            } else {
                throw new FieldPlanningException("Failed to get field planning details: " + 
                    (response != null ? response.getMessage() : "Unknown error"));
            }
        } catch (RestClientException e) {
            log.error("Error getting field planning details", e);
            throw new FieldPlanningException("Failed to get field planning details", e);
        }
    }
    
    /**
     * Get planning details for a single form
     */
    public Map<String, Object> getPlanningDetailsForForm(String formId) {
        try {
            log.info("Getting field planning details for form: {}", formId);
            
            String url = baseUrl + "/field-plan/" + formId;
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(new HashMap<>(), headers);
            
            ApiResponse<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<ApiResponse<Map<String, Object>>>() {}
            ).getBody();
            
            if (response != null && response.isSuccess() && response.getData() != null) {
                log.info("Successfully retrieved planning details for form: {}", formId);
                return response.getData();
            } else {
                throw new FieldPlanningException("Failed to get planning details for form: " + formId);
            }
        } catch (RestClientException e) {
            log.error("Error getting planning details for form: {}", formId, e);
            throw new FieldPlanningException("Failed to get planning details for " + formId, e);
        }
    }
}
