package com.luhnify.validation;

import com.luhnify.validation.model.ValidationPayload;
import com.luhnify.validation.model.ValidationResult;
import com.luhnify.validation.exception.*;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;

class ValidationClientTest {

    private static final String MOCK_API_KEY = "TEST_SECRET_KEY";
    
    
    public static MockWebServer mockBackEnd;
    
    private ValidationClient client;
    private ValidationPayload mockPayload;
    
    @BeforeAll
    static void setUp() throws IOException {
        mockBackEnd = new MockWebServer();
        mockBackEnd.start();
    }
    
    @BeforeEach
    void initialize() {
        String baseUrl = mockBackEnd.url("/").toString().replaceAll("/$", "");
        
        client = new ValidationClient(MOCK_API_KEY, baseUrl); 
        
        mockPayload = new ValidationPayload("es", "dni", "12345678Z");
    }

    @AfterAll
    static void tearDown() throws IOException {
        mockBackEnd.shutdown();
    }
    
    @Test
    void constructorShouldThrowExceptionIfApiKeyIsMissing() {
        IllegalArgumentException e1 = assertThrows(IllegalArgumentException.class, () -> {
            new ValidationClient(null);
        });
        assertEquals("API Key is required.", e1.getMessage());
        
        IllegalArgumentException e2 = assertThrows(IllegalArgumentException.class, () -> {
            new ValidationClient("");
        });
        assertEquals("API Key is required.", e2.getMessage());
    }

    @Test
    void validateDocumentShouldReturnResultOn200OK() throws Exception {
        mockBackEnd.enqueue(new MockResponse()
            .setResponseCode(200)
            .addHeader("Content-Type", "application/json")
            .setBody("{\"valid\": true, \"message\": \"Document is valid.\"}"));

        ValidationResult result = client.validateDocument(mockPayload);
        
        assertTrue(result.isValid());
        assertEquals("Document is valid.", result.getMessage());
    }

    @Test
    void validateDocumentShouldThrowApiUsageLimitExceededExceptionOn403() {
        mockBackEnd.enqueue(new MockResponse()
            .setResponseCode(403)
            .addHeader("Content-Type", "application/json")
            .setBody("{\"message\": \"Daily usage limit exceeded.\"}"));

        assertThrows(ApiUsageLimitExceededException.class, () -> {
            client.validateDocument(mockPayload);
        });
    }
    
    @Test
    void validateDocumentShouldThrowDocumentValidationExceptionOn422() {
        mockBackEnd.enqueue(new MockResponse()
            .setResponseCode(422)
            .addHeader("Content-Type", "application/json")
            .setBody("{\"valid\": false, \"message\": \"Validation failed.\", \"errors\": \"Invalid number format.\", \"expected_format\": \"12345678Z\"}"));

        DocumentValidationException exception = assertThrows(DocumentValidationException.class, () -> {
            client.validateDocument(mockPayload);
        });
        
        assertEquals("Invalid number format.", exception.getValidationErrorDetails());
    }
    
    @Test
    void validateDocumentShouldThrowApiExceptionOn500() {
        mockBackEnd.enqueue(new MockResponse()
            .setResponseCode(500)
            .addHeader("Content-Type", "application/json")
            .setBody("{\"message\": \"Server encountered an issue.\"}"));

        ApiException exception = assertThrows(ApiException.class, () -> {
            client.validateDocument(mockPayload);
        });
        
        assertEquals(500, exception.getStatusCode());
        assertEquals("Server encountered an issue.", exception.getMessage());
    }
}