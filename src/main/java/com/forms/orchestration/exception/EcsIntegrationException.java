package com.forms.orchestration.exception;

/**
 * Exception thrown when ECS integration fails
 */
public class EcsIntegrationException extends OrchestrationException {
    public EcsIntegrationException(String message) {
        super(message);
    }

    public EcsIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
