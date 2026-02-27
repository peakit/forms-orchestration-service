package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Mapping between a rule operand and its data dictionary approved name.
 * Example: age (rule operand) -> INSURER.AGE (data dictionary approved name)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OperandMapping {
    
    /**
     * Rule operand variable name (e.g., age, income, location)
     */
    private String operandName;
    
    /**
     * Data dictionary approved field name (e.g., INSURER.AGE, CUSTOMER.INCOME)
     */
    private String dataDictionaryName;
    
    /**
     * Description of the mapping
     */
    private String description;
}
