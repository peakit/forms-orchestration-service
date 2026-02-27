package com.forms.orchestration.exception;

/**
 * Exception thrown when rules evaluation fails
 */
public class RulesEvaluationException extends OrchestrationException {
    public RulesEvaluationException(String message) {
        super(message);
    }

    public RulesEvaluationException(String message, Throwable cause) {
        super(message, cause);
    }
}
