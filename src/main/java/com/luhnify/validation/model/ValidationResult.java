package com.luhnify.validation.model;

import java.util.Map;

public class ValidationResult {
    private boolean valid;
    private String message;
    private String errors; 
    private String expected_format; 
    
    public boolean isValid() {
        return valid;
    }

    public String getMessage() {
        return message;
    }

    /**
     * Retrieves the high-level error message (often a string) for validation failures (status 422).
     * This field is typically null or absent on success (valid = true).
     */
    public String getErrors() {
        return errors;
    }

    /**
     * Retrieves the expected format if the document failed validation.
     * This field is typically null or absent on success (valid = true).
     */
    public String getExpectedFormat() {
        return expected_format;
    }
}