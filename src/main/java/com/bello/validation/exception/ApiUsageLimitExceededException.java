package com.bello.validation.exception;

public class ApiUsageLimitExceededException extends ApiException {
    public ApiUsageLimitExceededException(String message, Integer statusCode) {
        super(message, statusCode, null);
    }
}