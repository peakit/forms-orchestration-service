package com.forms.orchestration.exception;

/**
 * Exception thrown when field planning fails
 */
public class FieldPlanningException extends OrchestrationException {
    public FieldPlanningException(String message) {
        super(message);
    }

    public FieldPlanningException(String message, Throwable cause) {
        super(message, cause);
    }
}
