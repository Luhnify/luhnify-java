package com.luhnify.validation.exception;

public class ApiUsageLimitExceededException extends ApiException {
    public ApiUsageLimitExceededException(String message, Integer statusCode) {
        super(message, statusCode, null);
    }
}