package com.financedashboard.exception;

import org.springframework.graphql.execution.ErrorType;

public class AppException extends RuntimeException {
    private final ErrorType errorType;

    public AppException(String message, ErrorType errorType) {
        super(message);
        this.errorType = errorType;
    }

    public ErrorType getErrorType() {
        return errorType;
    }
}
