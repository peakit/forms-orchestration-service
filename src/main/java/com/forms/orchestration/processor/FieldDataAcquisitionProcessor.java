package com.forms.orchestration.processor;

import com.forms.orchestration.dto.GetApplicableFormsRequest;
import com.forms.orchestration.dto.OperandMapping;
import com.forms.orchestration.dto.FieldMetadataResponse;
import com.forms.orchestration.dto.DataDictionaryField;
import com.forms.orchestration.dto.ApplicableFormsResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;

/**
 * Processor to acquire field values from field-data-acquirer service
 * Gets the actual values for the mapped data dictionary fields
 */
@Slf4j
@Component
public class FieldDataAcquisitionProcessor implements Processor {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${field-acquirer.service.url:http://localhost:8084}")
    private String fieldAcquirerUrl;

    @Override
    public void process(Exchange exchange) throws Exception {
        log.info("Processing field data acquisition");

        GetApplicableFormsRequest request = exchange.getProperty("originalRequest", GetApplicableFormsRequest.class);
        @SuppressWarnings("unchecked")
        List<OperandMapping> fieldMappings = exchange.getProperty("fieldMappings", List.class);
        FieldMetadataResponse metadataResponse = exchange.getProperty("formMetadata", FieldMetadataResponse.class);

        try {
            if (fieldMappings == null || fieldMappings.isEmpty()) {
                throw new RuntimeException("No field mappings available for acquisition");
            }

            if (metadataResponse == null || metadataResponse.getFieldMetadata() == null) {
                throw new RuntimeException("No field metadata available for acquisition");
            }

            // Build field acquisition request with customerId and policyId
            Map<String, Object> fieldAcquisitionRequest = buildFieldAcquisitionRequest(
                    fieldMappings, 
                    metadataResponse.getFieldMetadata(),
                    request.getCustomerId(),
                    request.getPolicyId()
            );

            log.info("Acquiring {} field values from field-acquirer service", fieldMappings.size());

            // Call field-acquirer service
            String url = fieldAcquirerUrl + "/acquire/fields";
            Map<String, Object> fieldValues = restTemplate.postForObject(
                    url,
                    fieldAcquisitionRequest,
                    Map.class
            );

            log.info("Successfully acquired field values");

            // Store the field values for later use
            exchange.setProperty("fieldValues", fieldValues);
            exchange.setProperty("fieldMappings", fieldMappings);

            exchange.getIn().setBody(fieldValues);

        } catch (Exception e) {
            log.error("Error acquiring field data", e);
            throw new RuntimeException("Failed to acquire field data: " + e.getMessage(), e);
        }
    }

    /**
     * Build field acquisition request with resource identifiers using convention: <domain>Id
     */
    private Map<String, Object> buildFieldAcquisitionRequest(List<OperandMapping> mappings,
                                                              Map<String, DataDictionaryField> fieldMetadata,
                                                              String customerId,
                                                              String policyId) {
        Map<String, Object> request = new HashMap<>();
        request.put("fields", buildFieldList(mappings, fieldMetadata));
        
        // Build resourceIdentifiers map following convention: <domain>Id
        Map<String, Object> resourceIdentifiers = new HashMap<>();
        if (customerId != null) {
            resourceIdentifiers.put("customerId", customerId);
            log.debug("Added customerId to resource identifiers: {}", customerId);
        }
        if (policyId != null) {
            resourceIdentifiers.put("policyId", policyId);
            log.debug("Added policyId to resource identifiers: {}", policyId);
        }
        
        if (!resourceIdentifiers.isEmpty()) {
            // Build ResourceIdentifiers object with identifiers map
            Map<String, Object> resourceIdObj = new HashMap<>();
            resourceIdObj.put("identifiers", resourceIdentifiers);
            request.put("resourceIdentifiers", resourceIdObj);
        }
        
        return request;
    }

    /**
     * Build field list from field mappings using metadata
     */
    private List<Map<String, String>> buildFieldList(List<OperandMapping> mappings, 
                                                      Map<String, DataDictionaryField> fieldMetadata) {
        List<Map<String, String>> fields = new ArrayList<>();
        
        for (OperandMapping mapping : mappings) {
            String dataDictionaryName = mapping.getDataDictionaryName();
            DataDictionaryField metadata = fieldMetadata.get(dataDictionaryName);
            
            if (metadata == null) {
                log.warn("No metadata found for field: {}", dataDictionaryName);
                continue;
            }
            
            Map<String, String> field = new HashMap<>();
            field.put("name", metadata.getName());
            
            String resolverName = extractResolverName(metadata.getSourceLocation());
            if (resolverName == null || resolverName.isBlank()) {
                resolverName = metadata.getDataDomain();
            }
            field.put("resKey", resolverName);
            
            // Use dataDomain from metadata
            field.put("dataDomain", metadata.getDataDomain() != null ? 
                     metadata.getDataDomain() : "customer"); // Default to customer if null
            
            fields.add(field);
        }
        
        return fields;
    }

    private String extractResolverName(String sourceLocation) {
        if (sourceLocation != null && sourceLocation.startsWith("res_key:")) {
            String[] parts = sourceLocation.split(":", 3);
            if (parts.length >= 2) {
                return parts[1];
            }
        }
        return null;
    }

}
