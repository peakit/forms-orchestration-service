package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

/**
 * Response containing the rule operands extracted from applicable rules.
 * Rule operands are the variable names used in rule expressions.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RuleOperandsResponse {
    
    /**
     * List of unique rule operand variable names (e.g., age, income, location)
     */
    private Set<String> operands;
    
    /**
     * Number of rules evaluated
     */
    private Integer rulesCount;
    
    /**
     * Status message
     */
    private String message;
}
