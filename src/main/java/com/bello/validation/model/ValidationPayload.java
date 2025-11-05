package com.bello.validation.model;

public class ValidationPayload {
    private final String country_code;
    private final String document_type;
    private final String document_number;
    
    // Constructor (para inicializar el payload)
    public ValidationPayload(String countryCode, String documentType, String documentNumber) {
        this.country_code = countryCode;
        this.document_type = documentType;
        this.document_number = documentNumber;
    }
    
    // Getters (opcionales, pero buena práctica)
    public String getCountryCode() {
        return country_code;
    }

    public String getDocumentType() {
        return document_type;
    }

    public String getDocumentNumber() {
        return document_number;
    }
}