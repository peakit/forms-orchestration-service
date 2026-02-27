package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * FormMetadata represents metadata about a form from form-metadata-acquirer service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FormMetadata {
    private String formId;
    private String formName;
    private String version;
    private String description;
    private List<String> requiredFields;
    private List<String> optionalFields;
    private List<String> validJurisdictions;
}
