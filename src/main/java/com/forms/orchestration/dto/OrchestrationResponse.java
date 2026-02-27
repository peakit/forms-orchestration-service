package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * OrchestrationResponse is returned to the client after forms processing.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrchestrationResponse {
    private String orchestrationId;
    private String status; // INITIATED, IN_PROGRESS, COMPLETED, FAILED
    private List<String> applicableForms;
    private Map<String, FormDetails> formDetails;
    private EcsPayload ecsPayload;
    private String message;
    private LocalDateTime timestamp;
    private long processingTimeMs;
    private List<String> errors;
}
