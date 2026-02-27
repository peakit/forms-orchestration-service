package com.forms.orchestration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Response DTO containing metadata for multiple fields
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FieldMetadataResponse {
    
    /**
     * Map of field name to field metadata
     * Key: data dictionary field name
     * Value: DataDictionaryField containing field properties
     */
    private Map<String, DataDictionaryField> fieldMetadata;
    
    /**
     * Number of fields processed
     */
    private Integer fieldsCount;
    
    /**
     * Status message
     */
    private String message;
}
