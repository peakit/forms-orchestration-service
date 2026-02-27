package com.forms.orchestration.route;

import com.forms.orchestration.client.FieldAcquirerServiceClient;
import com.forms.orchestration.dto.AggregatedFormData;
import com.forms.orchestration.dto.FieldAcquisitionResponse;
import com.forms.orchestration.dto.FieldInfo;
import com.forms.orchestration.dto.OrchestrationRequest;
import com.forms.orchestration.dto.ResolvedField;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Route to acquire normalized field data for applicable forms
 */
@Slf4j
@Component
public class FieldAcquisitionRoute extends RouteBuilder {
    
    @Autowired
    private FieldAcquirerServiceClient fieldAcquirerClient;
    
    @Override
    public void configure() throws Exception {
        from("direct:acquireFieldData")
            .id("fieldAcquisitionRoute")
            .log("Acquiring normalized field data")
            .process((Exchange exchange) -> {
                AggregatedFormData aggregatedData = (AggregatedFormData) exchange.getProperty("aggregatedData");
                
                try {
                    if (aggregatedData.getApplicableForms() != null && !aggregatedData.getApplicableForms().isEmpty()) {
                        Map<String, List<FieldInfo>> formFields = extractFieldsByForm(aggregatedData.getPlanningData());
                        List<FieldInfo> allFields = formFields.values().stream()
                                .flatMap(List::stream)
                                .collect(Collectors.toList());

                        FieldAcquisitionResponse response = fieldAcquirerClient.acquireFields(allFields);

                        Map<String, Map<String, Object>> fieldData = mapResolvedFieldsToForms(formFields, response);

                        aggregatedData.setFieldData(fieldData);
                        log.info("Field data acquired for {} forms", fieldData.size());
                    }
                } catch (Exception e) {
                    log.error("Error acquiring field data", e);
                    throw e;
                }
            });
    }

    @SuppressWarnings("unchecked")
    private Map<String, List<FieldInfo>> extractFieldsByForm(Map<String, Map<String, Object>> planningData) {
        Map<String, List<FieldInfo>> result = new HashMap<>();

        if (planningData == null) {
            return result;
        }

        for (Map.Entry<String, Map<String, Object>> entry : planningData.entrySet()) {
            String formId = entry.getKey();
            Map<String, Object> plan = entry.getValue();

            Object fieldsObj = plan != null ? plan.get("fieldsToGet") : null;
            List<FieldInfo> fields = new ArrayList<>();

            if (fieldsObj instanceof List<?>) {
                for (Object item : (List<?>) fieldsObj) {
                    if (item instanceof FieldInfo) {
                        fields.add((FieldInfo) item);
                    } else if (item instanceof Map<?, ?>) {
                        Map<String, Object> fieldMap = (Map<String, Object>) item;
                        FieldInfo fieldInfo = FieldInfo.builder()
                                .name(Objects.toString(fieldMap.get("name"), null))
                                .resKey(Objects.toString(fieldMap.get("resKey"), null))
                                .dataDomain(Objects.toString(fieldMap.get("dataDomain"), null))
                                .build();
                        fields.add(fieldInfo);
                    }
                }
            }

            result.put(formId, fields);
        }

        return result;
    }

    private Map<String, Map<String, Object>> mapResolvedFieldsToForms(
            Map<String, List<FieldInfo>> formFields,
            FieldAcquisitionResponse response) {
        Map<String, Map<String, Object>> fieldData = new HashMap<>();
        List<ResolvedField> resolvedFields = response != null ? response.getResolvedFields() : null;

        if (resolvedFields == null) {
            resolvedFields = List.of();
        }

        for (Map.Entry<String, List<FieldInfo>> entry : formFields.entrySet()) {
            String formId = entry.getKey();
            List<FieldInfo> fields = entry.getValue();

            Map<String, Object> formValues = new HashMap<>();
            for (FieldInfo fieldInfo : fields) {
                ResolvedField resolved = resolvedFields.stream()
                    .filter(rf -> Objects.equals(rf.getName(), fieldInfo.getName()))
                        .findFirst()
                        .orElse(null);

                if (resolved != null && resolved.isResolved()) {
                    formValues.put(fieldInfo.getName(), resolved.getValue());
                }
            }

            fieldData.put(formId, formValues);
        }

        return fieldData;
    }
}
