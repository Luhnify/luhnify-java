package com.bello.validation;

import com.bello.validation.model.ValidationPayload;
import com.bello.validation.model.ValidationResult;
import com.bello.validation.exception.*;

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
    
    // 1. Declarar MockWebServer
    public static MockWebServer mockBackEnd;
    
    private ValidationClient client;
    private ValidationPayload mockPayload;
    
    // 2. Iniciar el servidor antes de todos los tests
    @BeforeAll
    static void setUp() throws IOException {
        mockBackEnd = new MockWebServer();
        mockBackEnd.start(); // Inicia el servidor mock
    }
    
    // 3. Configurar el cliente antes de cada test
    @BeforeEach
    void initialize() {
        // 1. OBTENER LA URL DINÁMICA DEL MOCKSERVER
        // Esto obtiene algo como "http://localhost:port/"
        String baseUrl = mockBackEnd.url("/").toString().replaceAll("/$", "");
        
        // 2. INYECTAR LA URL EN EL CLIENTE
        // ESTO REQUIERE QUE EL CONSTRUCTOR DE ValidationClient ACEPTA DOS ARGUMENTOS
        client = new ValidationClient(MOCK_API_KEY, baseUrl); 
        
        mockPayload = new ValidationPayload("es", "dni", "12345678Z");
    }

    // 4. Detener el servidor después de todos los tests
    @AfterAll
    static void tearDown() throws IOException {
        mockBackEnd.shutdown();
    }
    
    // --- Test 1: Constructor Validation ---
    @Test
    void constructorShouldThrowExceptionIfApiKeyIsMissing() {
        // [Este test ya pasa sin mocks]
        IllegalArgumentException e1 = assertThrows(IllegalArgumentException.class, () -> {
            new ValidationClient(null);
        });
        assertEquals("API Key is required.", e1.getMessage());
        
        IllegalArgumentException e2 = assertThrows(IllegalArgumentException.class, () -> {
            new ValidationClient("");
        });
        assertEquals("API Key is required.", e2.getMessage());
    }

    // --- Test 2: 200 OK (Éxito) ---
    @Test
    void validateDocumentShouldReturnResultOn200OK() throws Exception {
        // 1. Encolar la respuesta 200
        mockBackEnd.enqueue(new MockResponse()
            .setResponseCode(200)
            .addHeader("Content-Type", "application/json")
            .setBody("{\"valid\": true, \"message\": \"Document is valid.\"}"));

        // 2. Ejecutar la validación
        ValidationResult result = client.validateDocument(mockPayload);
        
        // 3. Verificaciones
        assertTrue(result.isValid());
        assertEquals("Document is valid.", result.getMessage());
    }

    // --- Test 3: 403 Api Usage Limit Exceeded ---
    @Test
    void validateDocumentShouldThrowApiUsageLimitExceededExceptionOn403() {
        // 1. Encolar la respuesta 403
        mockBackEnd.enqueue(new MockResponse()
            .setResponseCode(403)
            .addHeader("Content-Type", "application/json")
            .setBody("{\"message\": \"Daily usage limit exceeded.\"}"));

        // 2. Esperar la excepción
        assertThrows(ApiUsageLimitExceededException.class, () -> {
            client.validateDocument(mockPayload);
        });
    }
    
    // --- Test 4: 422 Document Validation Error ---
    @Test
    void validateDocumentShouldThrowDocumentValidationExceptionOn422() {
        // 1. Encolar la respuesta 422
        mockBackEnd.enqueue(new MockResponse()
            .setResponseCode(422)
            .addHeader("Content-Type", "application/json")
            .setBody("{\"valid\": false, \"message\": \"Validation failed.\", \"errors\": \"Invalid number format.\", \"expected_format\": \"12345678Z\"}"));

        // 2. Esperar la excepción
        DocumentValidationException exception = assertThrows(DocumentValidationException.class, () -> {
            client.validateDocument(mockPayload);
        });
        
        // 3. Verificar detalles
        assertEquals("Invalid number format.", exception.getValidationErrorDetails());
    }
    
    // --- Test 5: 500 Internal Server Error ---
    @Test
    void validateDocumentShouldThrowApiExceptionOn500() {
        // 1. Encolar la respuesta 500
        mockBackEnd.enqueue(new MockResponse()
            .setResponseCode(500)
            .addHeader("Content-Type", "application/json")
            .setBody("{\"message\": \"Server encountered an issue.\"}"));

        // 2. Esperar la excepción general
        ApiException exception = assertThrows(ApiException.class, () -> {
            client.validateDocument(mockPayload);
        });
        
        // 3. Verificar detalles
        assertEquals(500, exception.getStatusCode());
        assertEquals("Server encountered an issue.", exception.getMessage());
    }
}