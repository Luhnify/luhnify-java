package com.bello.validation;

import com.google.gson.Gson;
import com.bello.validation.model.ValidationPayload;
import com.bello.validation.model.ValidationResult;
import com.bello.validation.exception.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class ValidationClient {
    private final String baseUrl; // Variable de instancia, no estática
    private final String apiKey; // Variable para almacenar la API Key
    private final HttpClient httpClient;
    private final Gson gson = new Gson();

    private static final String DEFAULT_BASE_URL = "https://api.bello.com/v1";

    /**
     * Constructor para uso normal, usa la URL de producción por defecto.
     */
    public ValidationClient(String apiKey) {
        this(apiKey, DEFAULT_BASE_URL);
    }

    /**
     * Constructor usado para inyección de URL, ideal para testing con MockWebServer.
     */
    public ValidationClient(String apiKey, String baseUrl) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("API Key is required.");
        }
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        
        // Inicializa el cliente HTTP
        this.httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .build();
    }

    public ValidationResult validateDocument(ValidationPayload payload) throws ApiException {
        try {
            String jsonPayload = gson.toJson(payload);
            
            HttpRequest request = HttpRequest.newBuilder()
                // Usa la variable de instancia 'baseUrl'
                .uri(URI.create(this.baseUrl + "/validate-document"))
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + this.apiKey) // Usamos la API Key real
                .header("Content-Type", "application/json")
                .timeout(java.time.Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            int status = response.statusCode();
            String body = response.body();

            if (status >= 200 && status < 300) {
                // Éxito
                return gson.fromJson(body, ValidationResult.class);
            } else {
                // Manejo de errores basado en el estado
                handleHttpError(status, body);
                // Esto es solo para satisfacer el compilador
                throw new ApiException("Unexpected error flow.", status, null); 
            }
        } catch (java.io.IOException e) {
            // Este es el error que captura MockWebServer si no intercepta la llamada
            throw new ApiException("Network or IO error: " + e.getMessage(), null, null);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Request interrupted.", null, null);
        }
    }

    // Método privado para manejar la lógica de excepciones
    private void handleHttpError(int status, String body) throws ApiException {
        // Asume que el cuerpo del error es un mapa JSON
        Map<String, Object> errorData = gson.fromJson(body, new com.google.gson.reflect.TypeToken<Map<String, Object>>(){}.getType());
        String message = (String) errorData.getOrDefault("message", "Unknown API Error.");
        String validationErrorDetails = (String) errorData.get("errors"); // Capturamos 'errors' como String

        switch (status) {
            case 403:
                throw new ApiUsageLimitExceededException(message, status);
            case 422:
                // Lanzamos la excepción de validación con los detalles del error
                throw new DocumentValidationException(message, validationErrorDetails);
            default:
                throw new ApiException(message, status, validationErrorDetails);
        }
    }
}