package com.forms.orchestration.exception;

/**
 * Base exception for orchestration service
 */
public class OrchestrationException extends RuntimeException {
    public OrchestrationException(String message) {
        super(message);
    }

    public OrchestrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
