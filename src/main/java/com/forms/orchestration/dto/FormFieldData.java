package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * FormFieldData represents the field data for a specific form.
 * Contains normalized business objects from field-acquirer service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FormFieldData {
    private String formId;
    private String formName;
    /**
     * Field name to value mapping with normalized business objects
     */
    private Map<String, Object> fieldValues;
}
