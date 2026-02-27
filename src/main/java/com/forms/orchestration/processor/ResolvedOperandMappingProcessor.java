package com.forms.orchestration.processor;

import com.forms.orchestration.dto.MappedDataDictionaryResponse;
import com.forms.orchestration.dto.OperandMapping;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Processor to reverse-map resolved data dictionary field names back to rule operands
 * Calls generic-mapper-service to get the reverse mapping
 */
@Slf4j
@Component
public class ResolvedOperandMappingProcessor implements Processor {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${generic-mapper.service.url:http://localhost:8089}")
    private String genericMapperUrl;

    @Override
    public void process(Exchange exchange) throws Exception {
        log.info("Processing reverse operand mapping for resolved fields");

        @SuppressWarnings("unchecked")
        Map<String, Object> fieldValues = exchange.getProperty("fieldValues", Map.class);

        if (fieldValues == null || fieldValues.isEmpty()) {
            log.warn("No field values available for reverse mapping");
            exchange.setProperty("fieldValues", new HashMap<>());
            exchange.getIn().setBody(new HashMap<>());
            return;
        }

        List<Map<String, Object>> resolvedFields = extractResolvedFields(fieldValues);
        if (resolvedFields.isEmpty()) {
            log.warn("No resolved fields found for reverse mapping");
            exchange.setProperty("fieldValues", new HashMap<>());
            exchange.getIn().setBody(new HashMap<>());
            return;
        }

        Map<String, Object> dataDictionaryValues = new HashMap<>();
        Set<String> dataDictionaryNames = new HashSet<>();
        for (Map<String, Object> field : resolvedFields) {
            String name = field.get("name") != null ? field.get("name").toString() : null;
            Object value = field.get("value");
            Object resolved = field.get("resolved");

            if (name == null || Boolean.FALSE.equals(resolved)) {
                continue;
            }

            dataDictionaryNames.add(name);
            dataDictionaryValues.put(name, value);
        }

        if (dataDictionaryNames.isEmpty()) {
            log.warn("No data dictionary names available for reverse mapping");
            exchange.setProperty("fieldValues", new HashMap<>());
            exchange.getIn().setBody(new HashMap<>());
            return;
        }

        // Call generic-mapper-service to reverse map data dictionary names to operands
        String url = genericMapperUrl + "/api/mapper/map-data-dictionary";
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("dataDictionaryNames", dataDictionaryNames);

        MappedDataDictionaryResponse mappingResponse = restTemplate.postForObject(
                url,
                requestBody,
                MappedDataDictionaryResponse.class
        );

        if (mappingResponse == null || mappingResponse.getMappings() == null) {
            log.warn("No reverse mappings returned from generic-mapper-service");
            exchange.setProperty("fieldValues", new HashMap<>());
            exchange.getIn().setBody(new HashMap<>());
            return;
        }

        Map<String, Object> operandValues = new HashMap<>();
        for (OperandMapping mapping : mappingResponse.getMappings()) {
            String operandName = mapping.getOperandName();
            String dataDictionaryName = mapping.getDataDictionaryName();

            if (operandName == null || dataDictionaryName == null) {
                continue;
            }

            if (dataDictionaryValues.containsKey(dataDictionaryName)) {
                operandValues.put(operandName, dataDictionaryValues.get(dataDictionaryName));
            }
        }

        log.info("Reverse mapping completed. Created {} operand values", operandValues.size());

        exchange.setProperty("fieldValues", operandValues);
        exchange.setProperty("operandValues", operandValues);
        exchange.getIn().setBody(operandValues);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> extractResolvedFields(Map<String, Object> fieldValues) {
        Object resolvedFieldsObj = fieldValues.get("resolvedFields");
        if (!(resolvedFieldsObj instanceof List)) {
            return new ArrayList<>();
        }

        List<?> rawList = (List<?>) resolvedFieldsObj;
        List<Map<String, Object>> resolvedFields = new ArrayList<>();
        for (Object item : rawList) {
            if (item instanceof Map) {
                resolvedFields.add((Map<String, Object>) item);
            }
        }

        return resolvedFields;
    }
}
