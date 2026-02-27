package com.forms.orchestration.processor;

import com.forms.orchestration.client.FieldAcquirerServiceClient;
import com.forms.orchestration.dto.AggregatedFormData;
import com.forms.orchestration.dto.FieldAcquisitionResponse;
import com.forms.orchestration.dto.FieldInfo;
import com.forms.orchestration.dto.OrchestrationRequest;
import com.forms.orchestration.dto.ResolvedField;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Processor to fetch basic customer and policy data via field-acquirer service
 */
@Slf4j
@Component
public class CustomerPolicyDataProcessor implements Processor {

    private static final String CUSTOMER_KEY = "customer";
    private static final String POLICY_KEY = "policy";
    private static final String CUSTOMER_DOMAIN = "customer*.";
    private static final String POLICY_DOMAIN = "policy*.";

    private final FieldAcquirerServiceClient fieldAcquirerServiceClient;

    public CustomerPolicyDataProcessor(FieldAcquirerServiceClient fieldAcquirerServiceClient) {
        this.fieldAcquirerServiceClient = fieldAcquirerServiceClient;
    }

    @Override
    public void process(Exchange exchange) throws Exception {
        AggregatedFormData aggregatedData = (AggregatedFormData) exchange.getProperty("aggregatedData");
        OrchestrationRequest request = (OrchestrationRequest) exchange.getProperty("originalRequest");

        if (request == null) {
            log.warn("Original request is missing; skipping customer/policy data enrichment");
            return;
        }

        Map<String, Object> contextData = request.getContextData();
        if (contextData == null) {
            contextData = new HashMap<>();
            request.setContextData(contextData);
        }

        Map<String, Object> customerData = ensureMap(contextData, CUSTOMER_KEY);
        Map<String, Object> policyData = ensureMap(contextData, POLICY_KEY);

        populateCustomerData(request, aggregatedData, contextData, customerData);
        populatePolicyData(request, aggregatedData, contextData, policyData);

        log.info("Basic customer/policy data populated");
    }

    private void populateCustomerData(OrchestrationRequest request,
                                      AggregatedFormData aggregatedData,
                                      Map<String, Object> contextData,
                                      Map<String, Object> customerData) {
        String customerId = request.getCustomerId();

        String firstName = getStringValue(customerData, "firstName", contextData, "customer.firstName");
        String lastName = getStringValue(customerData, "lastName", contextData, "customer.lastName");
        String gender = getStringValue(customerData, "gender", contextData, "customer.gender");
        String age = getStringValue(customerData, "age", contextData, "customer.age");

        if (customerId != null && !customerId.isBlank()) {
            List<FieldInfo> fieldsToResolve = new ArrayList<>();
            
            if (firstName == null) {
                fieldsToResolve.add(FieldInfo.builder().name(customerId).resKey("FIRST_NAME").dataDomain(CUSTOMER_DOMAIN).build());
            }
            if (lastName == null) {
                fieldsToResolve.add(FieldInfo.builder().name(customerId).resKey("LAST_NAME").dataDomain(CUSTOMER_DOMAIN).build());
            }
            if (age == null) {
                fieldsToResolve.add(FieldInfo.builder().name(customerId).resKey("AGE").dataDomain(CUSTOMER_DOMAIN).build());
            }
            if (gender == null) {
                fieldsToResolve.add(FieldInfo.builder().name(customerId).resKey("GENDER").dataDomain(CUSTOMER_DOMAIN).build());
            }

            if (!fieldsToResolve.isEmpty()) {
                Map<String, Object> resolvedValues = resolveFieldsViaFieldAcquirer(fieldsToResolve);
                
                if (firstName == null) firstName = (String) resolvedValues.get("FIRST_NAME");
                if (lastName == null) lastName = (String) resolvedValues.get("LAST_NAME");
                if (age == null) age = (String) resolvedValues.get("AGE");
                if (gender == null) gender = (String) resolvedValues.get("GENDER");
            }
        }

        putIfPresent(customerData, "firstName", firstName);
        putIfPresent(customerData, "lastName", lastName);
        putIfPresent(customerData, "gender", gender);
        putIfPresent(customerData, "age", age);

        aggregatedData.setCustomerFirstName(firstName);
        aggregatedData.setCustomerLastName(lastName);
        aggregatedData.setCustomerGender(gender);
        aggregatedData.setCustomerAge(age);
    }

    private void populatePolicyData(OrchestrationRequest request,
                                    AggregatedFormData aggregatedData,
                                    Map<String, Object> contextData,
                                    Map<String, Object> policyData) {
        String policyNumber = request.getPolicyNumber();

        String effectiveDate = getStringValue(policyData, "effectiveDate", contextData, "policy.effectiveDate");
        String expiryDate = getStringValue(policyData, "expiryDate", contextData, "policy.expiryDate");

        if (policyNumber != null && !policyNumber.isBlank()) {
            List<FieldInfo> fieldsToResolve = new ArrayList<>();
            
            if (effectiveDate == null) {
                fieldsToResolve.add(FieldInfo.builder().name(policyNumber).resKey("EFFECTIVE_DATE").dataDomain(POLICY_DOMAIN).build());
            }
            if (expiryDate == null) {
                fieldsToResolve.add(FieldInfo.builder().name(policyNumber).resKey("EXPIRY_DATE").dataDomain(POLICY_DOMAIN).build());
            }

            if (!fieldsToResolve.isEmpty()) {
                Map<String, Object> resolvedValues = resolveFieldsViaFieldAcquirer(fieldsToResolve);
                
                if (effectiveDate == null) effectiveDate = (String) resolvedValues.get("EFFECTIVE_DATE");
                if (expiryDate == null) expiryDate = (String) resolvedValues.get("EXPIRY_DATE");
            }
        }

        putIfPresent(policyData, "effectiveDate", effectiveDate);
        putIfPresent(policyData, "expiryDate", expiryDate);

        aggregatedData.setPolicyEffectiveDate(effectiveDate);
        aggregatedData.setPolicyExpiryDate(expiryDate);
    }

    private Map<String, Object> resolveFieldsViaFieldAcquirer(List<FieldInfo> fields) {
        try {
            FieldAcquisitionResponse response = fieldAcquirerServiceClient.acquireFields(fields);

            if (response != null && response.getResolvedFields() != null) {
                return response.getResolvedFields().stream()
                        .filter(ResolvedField::isResolved)
                        .collect(Collectors.toMap(
                                ResolvedField::getResKey,
                                rf -> rf.getValue() != null ? String.valueOf(rf.getValue()) : null,
                                (v1, v2) -> v1
                        ));
            }
        } catch (Exception e) {
            log.warn("Failed to resolve fields via field-acquirer", e);
        }
        return new HashMap<>();
    }

    private Map<String, Object> ensureMap(Map<String, Object> contextData, String key) {
        Object existing = contextData.get(key);
        if (existing instanceof Map) {
            return (Map<String, Object>) existing;
        }

        Map<String, Object> newMap = new HashMap<>();
        contextData.put(key, newMap);
        return newMap;
    }

    private String getStringValue(Map<String, Object> map, String key,
                                  Map<String, Object> contextData, String fallbackKey) {
        Object value = map.get(key);
        if (value == null && contextData != null) {
            value = contextData.get(fallbackKey);
        }
        return value != null ? String.valueOf(value) : null;
    }

    private void putIfPresent(Map<String, Object> map, String key, String value) {
        if (value != null) {
            map.put(key, value);
        }
    }
}
