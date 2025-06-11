package com.example.documentsearch.config;

import com.example.documentsearch.dto.ErrorResponse;
import com.example.documentsearch.validation.ObjectValidator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.http.server.reactive.MockServerHttpResponse;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalErrorHandlerTest {

    private GlobalErrorHandler globalErrorHandler;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        globalErrorHandler = new GlobalErrorHandler(objectMapper);
    }

    @Test
    void handle_ValidationError_ReturnsBadRequest() {
        // Setup
        ErrorResponse errorResponse = ErrorResponse.builder()
            .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
            .statusCode(HttpStatus.BAD_REQUEST.value())
            .message("Document type is required")
            .errors(Map.of("documentType", "Document type is required"))
            .build();

        ObjectValidator.ValidationError validationError = 
            new ObjectValidator.ValidationError(errorResponse);

        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/test"));

        // Execute
        Mono<Void> result = globalErrorHandler.handle(exchange, validationError);

        // Verify
        StepVerifier.create(result)
            .verifyComplete();

        MockServerHttpResponse response = exchange.getResponse();
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("application/json", response.getHeaders().getContentType().toString());
    }

    @Test
    void handle_ResponseStatusException_ReturnsCorrectStatus() {
        // Setup
        ResponseStatusException statusException = 
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found");

        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/test"));

        // Execute
        Mono<Void> result = globalErrorHandler.handle(exchange, statusException);

        // Verify
        StepVerifier.create(result)
            .verifyComplete();

        MockServerHttpResponse response = exchange.getResponse();
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("application/json", response.getHeaders().getContentType().toString());
    }

    @Test
    void handle_GenericException_ReturnsInternalServerError() {
        // Setup
        RuntimeException genericException = new RuntimeException("Something went wrong");

        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/test"));

        // Execute
        Mono<Void> result = globalErrorHandler.handle(exchange, genericException);

        // Verify
        StepVerifier.create(result)
            .verifyComplete();

        MockServerHttpResponse response = exchange.getResponse();
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("application/json", response.getHeaders().getContentType().toString());
    }

    @Test
    void handle_CommittedResponse_ReturnsError() {
        // Setup
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/test"));
        
        // Simulate committed response
        exchange.getResponse().setComplete();
        assertTrue(exchange.getResponse().isCommitted());

        RuntimeException exception = new RuntimeException("Test exception");

        // Execute
        Mono<Void> result = globalErrorHandler.handle(exchange, exception);

        // Verify
        StepVerifier.create(result)
            .expectError(RuntimeException.class)
            .verify();
    }
}