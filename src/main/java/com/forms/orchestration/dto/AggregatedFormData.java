package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * AggregatedFormData holds all aggregated information during orchestration processing.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AggregatedFormData {
    private String orchestrationId;
    private Set<String> availableForms;
    private Set<String> applicableForms;
    private Map<String, FormMetadata> formMetadata;
    private Map<String, Map<String, Object>> planningData;
    private Map<String, Map<String, Object>> fieldData;
    private String customerFirstName;
    private String customerLastName;
    private String customerGender;
    private String customerAge;
    private String policyEffectiveDate;
    private String policyExpiryDate;
    private DistributeConfig distributeConfig;
    private List<String> packageOrder;
    private String status;
    private List<String> errors;
}
