package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DistributeConfig specifies how the forms should be distributed.
 * Guides PubAPI on whether to render PDF or email forms.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DistributeConfig {
    /**
     * Distribution type: RENDER_PDF or EMAIL
     */
    @JsonProperty("type")
    private String type; // RENDER_PDF, EMAIL
    
    /**
     * List of email recipients when type is EMAIL
     */
    @JsonProperty("emailRecipients")
    private List<String> emailRecipients;
}
