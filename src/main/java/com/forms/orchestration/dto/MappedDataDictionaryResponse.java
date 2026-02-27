package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response containing mappings from rule operands to data dictionary approved names.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MappedDataDictionaryResponse {
    
    /**
     * List of operand to data dictionary name mappings
     */
    private List<OperandMapping> mappings;
    
    /**
     * Count of successfully mapped operands
     */
    private Integer mappedCount;
    
    /**
     * Status message
     */
    private String message;
}
