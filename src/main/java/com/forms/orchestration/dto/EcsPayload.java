package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * EcsPayload is the final payload sent to PubAPI for form generation.
 * Format expected by PubAPI:
 * {
 *   "forms": {
 *     "Auto123Form": {"field1": "value1", "field2": "value2"},
 *     "Auto234Form": {"field3": "value3", "field4": "value4"}
 *   },
 *   "distribute": {
 *     "type": "RENDER_PDF | EMAIL",
 *     "emailRecipients": ["email1@email.com", "email2@email.com"]
 *   },
 *   "package": ["Auto234Form", "Auto123Form"]
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EcsPayload {
    /**
     * Unique identifier for the orchestration request
     */
    @JsonProperty("orchestrationId")
    private String orchestrationId;
    
    /**
     * Map of form ID to form field values
     * Key: form ID (e.g., "Auto123Form")
     * Value: Map of field names to values
     */
    @JsonProperty("forms")
    private Map<String, Map<String, Object>> forms;
    
    /**
     * Distribution configuration for PubAPI
     */
    @JsonProperty("distribute")
    private DistributeConfig distribute;
    
    /**
     * Ordered list of form IDs for packaging
     */
    @JsonProperty("package")
    private List<String> packageOrder;
}
