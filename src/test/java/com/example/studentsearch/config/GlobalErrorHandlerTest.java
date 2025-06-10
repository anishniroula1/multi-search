package com.example.studentsearch.config;

import com.example.studentsearch.dto.ErrorResponse;
import com.example.studentsearch.validation.ObjectValidator.ValidationError;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalErrorHandlerTest {

    private ObjectMapper objectMapper;
    private GlobalErrorHandler errorHandler;
    private ServerWebExchange exchange;
    private ServerHttpResponse response;
    private HttpHeaders headers;
    private DataBufferFactory bufferFactory;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        errorHandler = new GlobalErrorHandler(objectMapper);

        exchange = mock(ServerWebExchange.class);
        response = mock(ServerHttpResponse.class);
        headers = mock(HttpHeaders.class);
        bufferFactory = new DefaultDataBufferFactory();

        when(exchange.getResponse()).thenReturn(response);
        when(response.getHeaders()).thenReturn(headers);
        when(response.bufferFactory()).thenReturn(bufferFactory);
        when(response.writeWith(any())).thenReturn(Mono.empty());
        when(response.isCommitted()).thenReturn(false);
    }

    @Test
    void handle_validationError_returnsBadRequest() throws Exception {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .error("Validation Error")
                .statusCode(400)
                .message("Validation failed")
                .build();
        ValidationError validationError = mock(ValidationError.class);
        when(validationError.getErrorResponse()).thenReturn(errorResponse);

        Mono<Void> result = errorHandler.handle(exchange, validationError);

        StepVerifier.create(result).expectComplete().verify();

        verify(response).setStatusCode(HttpStatus.BAD_REQUEST);
        verify(headers).setContentType(MediaType.APPLICATION_JSON);

        ArgumentCaptor<DataBuffer> captor = ArgumentCaptor.forClass(DataBuffer.class);
        verify(response).writeWith(argThat(publisher -> {
            DataBuffer buffer = Flux.from(publisher).blockFirst();
            assertNotNull(buffer);
            String json = new String(buffer.asByteBuffer().array()).trim();
            assertTrue(json.contains("Validation Error"));
            assertTrue(json.contains("Validation failed"));
            return true;
        }));
    }

    @Test
    void handle_responseStatusException_returnsCustomStatus() throws Exception {
        ResponseStatusException ex = new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found!");
        Mono<Void> result = errorHandler.handle(exchange, ex);

        StepVerifier.create(result).expectComplete().verify();

        verify(response).setStatusCode(HttpStatus.NOT_FOUND);
        verify(headers).setContentType(MediaType.APPLICATION_JSON);

        verify(response).writeWith(argThat(publisher -> {
            DataBuffer buffer = Flux.from(publisher).blockFirst();
            assertNotNull(buffer);
            String json = new String(buffer.asByteBuffer().array()).trim();
            assertTrue(json.contains("Not Found"));
            assertTrue(json.contains("Not found!"));
            return true;
        }));
    }

    @Test
    void handle_otherException_returnsInternalServerError() throws Exception {
        Exception ex = new Exception("Something went wrong");
        Mono<Void> result = errorHandler.handle(exchange, ex);

        StepVerifier.create(result).expectComplete().verify();

        verify(response).setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
        verify(headers).setContentType(MediaType.APPLICATION_JSON);

        verify(response).writeWith(argThat(publisher -> {
            DataBuffer buffer = Flux.from(publisher).blockFirst();
            assertNotNull(buffer);
            String json = new String(buffer.asByteBuffer().array()).trim();
            assertTrue(json.contains("Internal Server Error"));
            assertTrue(json.contains("An unexpected error occurred"));
            return true;
        }));
    }
}