package com.luhnify.validation.exception;

public class DocumentValidationException extends ApiException {
    public DocumentValidationException(String message, String validationErrorDetails) {
        super(message, 422, validationErrorDetails);
    }
    
    public String getValidationErrorDetails() {
        return (String) super.getErrors();
    }
}