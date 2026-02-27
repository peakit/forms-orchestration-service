package com.forms.orchestration.processor;

import com.forms.orchestration.dto.RuleOperandsResponse;
import com.forms.orchestration.dto.MappedDataDictionaryResponse;
import com.forms.orchestration.dto.OperandMapping;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;

/**
 * Processor to map rule operands to data dictionary approved names
 * Calls generic-mapper-service to get the mapping
 */
@Slf4j
@Component
public class OperandMappingProcessor implements Processor {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${generic-mapper.service.url:http://localhost:8089}")
    private String genericMapperUrl;

    @Override
    public void process(Exchange exchange) throws Exception {
        log.info("Processing operand mapping");

        RuleOperandsResponse operandsResponse = exchange.getProperty("ruleOperands", RuleOperandsResponse.class);

        try {
            if (operandsResponse == null || operandsResponse.getOperands() == null) {
                throw new RuntimeException("No rule operands available for mapping");
            }

            // Call generic-mapper-service to map operands
            String url = genericMapperUrl + "/api/mapper/map-operands";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("operands", operandsResponse.getOperands());

            MappedDataDictionaryResponse mappingResponse = restTemplate.postForObject(
                    url,
                    requestBody,
                    MappedDataDictionaryResponse.class
            );

            log.info("Mapped {} operands to data dictionary names",
                    mappingResponse != null ? mappingResponse.getMappedCount() : 0);

            // Store the result in the exchange
            exchange.setProperty("mappedDataDictionary", mappingResponse);
            exchange.getIn().setBody(mappingResponse);

        } catch (Exception e) {
            log.error("Error mapping operands", e);
            throw new RuntimeException("Failed to map operands: " + e.getMessage(), e);
        }
    }
}
