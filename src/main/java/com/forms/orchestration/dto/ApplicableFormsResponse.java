package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Final response containing the list of applicable forms.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApplicableFormsResponse {
    
    /**
     * List of form names applicable to the given context
     */
    private List<String> applicableForms;
    
    /**
     * Count of applicable forms
     */
    private Integer formsCount;
    
    /**
     * Additional metadata about the evaluation
     */
    private Map<String, Object> metadata;
    
    /**
     * Status message
     */
    private String message;
}
