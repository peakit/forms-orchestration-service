package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * Response containing rule operands extracted from applicable rules
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExtractedRuleOperandsResponse {
    
    /**
     * Set of unique operands extracted from all applicable rules
     */
    private Set<String> operands;
    
    /**
     * Number of rules that were evaluated
     */
    private Integer rulesCount;
    
    /**
     * Status message
     */
    private String message;
}
