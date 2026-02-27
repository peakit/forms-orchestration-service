package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.Map;

/**
 * DTO for Data Dictionary Field metadata
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DataDictionaryField {

    private String name;
    private String description;
    private String regexp;
    private String example;
    private String sourceLocation;
    private String dataDomain;
    private Map<String, Object> additionalMetadata;

    /**
     * Get dataDomain from field or fallback to additionalMetadata if available
     * Handles cases where additionalMetadata might be structured as:
     * 1. {"dataDomain": "value"} - direct key access
     * 2. {"key": "dataDomain", "value": "customer"} - key/value pair structure
     */
    public String getDataDomain() {
        if (dataDomain != null) {
            return dataDomain;
        }
        
        if (additionalMetadata != null) {
            // Try direct key access first
            if (additionalMetadata.containsKey("dataDomain")) {
                Object domain = additionalMetadata.get("dataDomain");
                if (domain instanceof String) {
                    return (String) domain;
                }
            }
            
            // Try key/value pair structure
            if (additionalMetadata.containsKey("key") && additionalMetadata.containsKey("value")) {
                Object keyObj = additionalMetadata.get("key");
                Object valueObj = additionalMetadata.get("value");
                if (keyObj instanceof String && "dataDomain".equals(keyObj) && valueObj instanceof String) {
                    return (String) valueObj;
                }
            }
        }
        
        return null;
    }

}
