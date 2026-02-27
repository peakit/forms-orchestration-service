package com.forms.orchestration.exception;

/**
 * Exception thrown when form metadata acquisition fails
 */
public class FormMetadataException extends OrchestrationException {
    public FormMetadataException(String message) {
        super(message);
    }

    public FormMetadataException(String message, Throwable cause) {
        super(message, cause);
    }
}
