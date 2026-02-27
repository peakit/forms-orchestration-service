package com.forms.orchestration.client;

import com.forms.orchestration.dto.ExtractedRuleOperandsResponse;
import com.forms.orchestration.exception.RulesEvaluationException;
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
 * HTTP client for rules-service-provider
 */
@Slf4j
@Component
public class RulesServiceProviderClient {
    
    private final RestTemplate restTemplate;
    
    @Value("${services.rules-service-provider.url:http://localhost:8091}")
    private String baseUrl;
    
    public RulesServiceProviderClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    /**
     * Evaluate rules and get applicable forms
     */
    public Set<String> getApplicableForms(String jurisdiction, String bindStage, String tenant, String lineOfBusiness,
                                         Map<String, Object> contextData) {
        try {
            log.info("Evaluating rules for jurisdiction={}, bindStage={}, tenant={}, lineOfBusiness={}",
                jurisdiction, bindStage, tenant, lineOfBusiness);
            
            String url = baseUrl + "/rules/applicable-forms";
            
            // Build request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("jurisdiction", jurisdiction);
            requestBody.put("bindStage", bindStage);
            requestBody.put("tenant", tenant);
            requestBody.put("lineOfBusiness", lineOfBusiness);
            requestBody.put("data", contextData);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            Set<String> response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<Set<String>>() {}
            ).getBody();
            
            if (response != null && !response.isEmpty()) {
                log.info("Successfully evaluated rules, found {} applicable forms", response.size());
                return response;
            } else {
                log.warn("No applicable forms found");
                return response != null ? response : Set.of();
            }
        } catch (RestClientException e) {
            log.error("Error evaluating rules", e);
            throw new RulesEvaluationException("Failed to evaluate rules", e);
        }
    }
    
    /**
     * Get detailed rule evaluation with all matches
     */
    public Map<String, Object> evaluateRulesDetailed(String jurisdiction, String bindStage, String tenant,
                                                    Map<String, Object> contextData) {
        try {
            log.info("Evaluating rules (detailed) for jurisdiction={}, bindStage={}, tenant={}", 
                jurisdiction, bindStage, tenant);
            
            String url = baseUrl + "/rules/evaluate";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("jurisdiction", jurisdiction);
            requestBody.put("bindStage", bindStage);
            requestBody.put("tenant", tenant);
            requestBody.put("data", contextData);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            // Response from rules-service-provider is RuleEvaluationResponse with applicableForms and ruleMatches
            org.springframework.core.ParameterizedTypeReference<Map<String, Object>> typeRef = 
                    new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>() {};
            
            Map<String, Object> response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.POST,
                    request,
                    typeRef
            ).getBody();
            
            if (response != null && !response.isEmpty()) {
                log.info("Successfully evaluated rules (detailed)");
                return response;
            } else {
                throw new RulesEvaluationException("Failed to evaluate rules: No response data");
            }
        } catch (RestClientException e) {
            log.error("Error evaluating rules (detailed)", e);
            throw new RulesEvaluationException("Failed to evaluate rules", e);
        }
    }

    /**
     * Extract rule operands for a given context
     */
    public ExtractedRuleOperandsResponse extractRuleOperands(String jurisdiction, String bindStage, 
                                                            String tenant, String lineOfBusiness) {
        try {
            log.info("Extracting rule operands for jurisdiction={}, bindStage={}, tenant={}, lob={}", 
                jurisdiction, bindStage, tenant, lineOfBusiness);
            
            String url = baseUrl + "/rules/operands/extract";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("jurisdiction", jurisdiction);
            requestBody.put("bindStage", bindStage);
            requestBody.put("tenant", tenant);
            requestBody.put("lineOfBusiness", lineOfBusiness);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            ExtractedRuleOperandsResponse response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.POST,
                    request,
                    ExtractedRuleOperandsResponse.class
            ).getBody();
            
            if (response != null) {
                log.info("Successfully extracted rule operands, found {} operands from {} rules",
                        response.getOperands() != null ? response.getOperands().size() : 0,
                        response.getRulesCount());
                return response;
            } else {
                throw new RulesEvaluationException("Failed to extract rule operands: No response data");
            }
        } catch (RestClientException e) {
            log.error("Error extracting rule operands", e);
            throw new RulesEvaluationException("Failed to extract rule operands", e);
        }
    }
}
