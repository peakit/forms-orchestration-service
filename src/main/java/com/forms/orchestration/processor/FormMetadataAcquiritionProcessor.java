package com.forms.orchestration.processor;

import com.forms.orchestration.dto.MappedDataDictionaryResponse;
import com.forms.orchestration.dto.OperandMapping;
import com.forms.orchestration.dto.FieldMetadataResponse;
import com.forms.orchestration.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;

/**
 * Processor to get form metadata for data dictionary fields
 * Calls form-metadata-acquirer service to get metadata for the mapped fields
 */
@Slf4j
@Component
public class FormMetadataAcquiritionProcessor implements Processor {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${form-metadata-acquirer.service.url:http://localhost:8081}")
    private String formMetadataAcquirerUrl;

    @Override
    public void process(Exchange exchange) throws Exception {
        log.info("Processing form metadata acquisition");

        MappedDataDictionaryResponse mappingResponse = exchange.getProperty("mappedDataDictionary", MappedDataDictionaryResponse.class);

        try {
            if (mappingResponse == null || mappingResponse.getMappings() == null) {
                throw new RuntimeException("No mapped data dictionary fields available");
            }

            // Collect all data dictionary names for which we need metadata
            Set<String> dataDictionaryNames = new HashSet<>();
            for (OperandMapping mapping : mappingResponse.getMappings()) {
                dataDictionaryNames.add(mapping.getDataDictionaryName());
            }

            log.info("Acquiring metadata for {} data dictionary fields", dataDictionaryNames.size());

            // Call form-metadata-acquirer service to get metadata
            String url = formMetadataAcquirerUrl + "/metadata/fields";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("fields", new ArrayList<>(dataDictionaryNames));
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody);
            
            ResponseEntity<ApiResponse<FieldMetadataResponse>> responseEntity = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<ApiResponse<FieldMetadataResponse>>() {}
            );

            ApiResponse<FieldMetadataResponse> apiResponse = responseEntity.getBody();
            
            if (apiResponse == null || !apiResponse.isSuccess() || apiResponse.getData() == null) {
                throw new RuntimeException("Invalid response from form-metadata-acquirer service");
            }
            
            FieldMetadataResponse metadataResponse = apiResponse.getData();

            log.info("Successfully acquired form metadata for {} fields", 
                    metadataResponse.getFieldsCount() != null ? metadataResponse.getFieldsCount() : 0);

            // Store field names, mappings, and metadata for later use in field acquisition
            exchange.setProperty("dataDictionaryNames", dataDictionaryNames);
            exchange.setProperty("fieldMappings", mappingResponse.getMappings());
            exchange.setProperty("formMetadata", metadataResponse);

            exchange.getIn().setBody(metadataResponse);

        } catch (Exception e) {
            log.error("Error acquiring form metadata", e);
            throw new RuntimeException("Failed to acquire form metadata: " + e.getMessage(), e);
        }
    }
}
