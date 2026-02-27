package com.forms.orchestration.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * PackageConfig specifies the order in which forms should be stitched in the final artifact.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PackageConfig {
    /**
     * Ordered list of form IDs - determines the order in final PDF/document
     */
    private List<String> formOrder;
}
