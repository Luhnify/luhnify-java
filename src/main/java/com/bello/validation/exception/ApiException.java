package com.luhnify.validation.exception;

public class ApiException extends RuntimeException {
    private final Integer statusCode;
    private final Object errors;

    public ApiException(String message, Integer statusCode, Object errors) {
        super(message);
        this.statusCode = statusCode;
        this.errors = errors;
    }
    
    public Integer getStatusCode() {
        return statusCode;
    }

    public Object getErrors() {
        return errors;
    }
}