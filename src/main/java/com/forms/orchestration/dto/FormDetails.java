package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * FormDetails aggregates metadata and field data for a form.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FormDetails {
    private String formId;
    private String formName;
    private String version;
    private List<String> requiredFields;
    private List<String> optionalFields;
    /**
     * Field name to value mapping
     */
    private Map<String, Object> fieldValues;
}
