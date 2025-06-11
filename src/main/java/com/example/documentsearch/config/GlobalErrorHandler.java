package com.example.documentsearch.config;

import com.example.documentsearch.dto.ErrorResponse;
import com.example.documentsearch.validation.ObjectValidator.ValidationError;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@Order(-2) // Higher priority than the default ErrorWebExceptionHandler
public class GlobalErrorHandler implements ErrorWebExceptionHandler {
    private final ObjectMapper objectMapper;

    public GlobalErrorHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();
        
        if (response.isCommitted()) {
            return Mono.error(ex);
        }

        try {
            if (ex instanceof ValidationError validationError) {
                response.setStatusCode(HttpStatus.BAD_REQUEST);
                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                
                String errorJson = objectMapper.writeValueAsString(validationError.getErrorResponse());
                DataBufferFactory bufferFactory = response.bufferFactory();
                DataBuffer buffer = bufferFactory.wrap(errorJson.getBytes());
                return response.writeWith(Mono.just(buffer));
            }

            if (ex instanceof ResponseStatusException statusEx) {
                response.setStatusCode(statusEx.getStatusCode());
                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                
                ErrorResponse errorResponse = ErrorResponse.builder()
                    .error(HttpStatus.valueOf(statusEx.getStatusCode().value()).getReasonPhrase())
                    .statusCode(statusEx.getStatusCode().value())
                    .message(statusEx.getReason())
                    .build();
                
                String errorJson = objectMapper.writeValueAsString(errorResponse);
                DataBufferFactory bufferFactory = response.bufferFactory();
                DataBuffer buffer = bufferFactory.wrap(errorJson.getBytes());
                return response.writeWith(Mono.just(buffer));
            }

            // Handle other exceptions
            ErrorResponse errorResponse = ErrorResponse.builder()
                .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("An unexpected error occurred")
                .build();

            response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            String errorJson = objectMapper.writeValueAsString(errorResponse);
            DataBufferFactory bufferFactory = response.bufferFactory();
            DataBuffer buffer = bufferFactory.wrap(errorJson.getBytes());
            return response.writeWith(Mono.just(buffer));
        } catch (Exception e) {
            return Mono.error(e);
        }
    }
} 