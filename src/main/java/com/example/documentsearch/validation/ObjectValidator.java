package com.example.documentsearch.validation;

import com.example.documentsearch.dto.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
public class ObjectValidator {
    private static final Logger log = LoggerFactory.getLogger(ObjectValidator.class);
    private final Validator validator;
    private final ObjectMapper objectMapper;

    public ObjectValidator(Validator validator, ObjectMapper objectMapper) {
        this.validator = validator;
        this.objectMapper = objectMapper;
    }

    public <T> Mono<T> validate(T obj) {
        log.debug("Validating object: {}", obj);
        Set<?> violations = validator.validate(obj);
        log.debug("Found {} violations", violations.size());
        
        if (!violations.isEmpty()) {
            Map<String, String> errors = new HashMap<>();
            violations.forEach(violation -> {
                ConstraintViolation<?> cv = (ConstraintViolation<?>) violation;
                String field = cv.getPropertyPath().toString();
                String message = cv.getMessage();
                log.debug("Validation error - field: {}, message: {}", field, message);
                errors.put(field, message);
            });
            log.debug("Validation failed with errors: {}", errors);

            ErrorResponse errorResponse = ErrorResponse.builder()
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .message(errors.values().iterator().next()) // Get first error message
                .errors(errors)
                .build();

            return Mono.error(() -> new ValidationError(errorResponse));
        }
        
        log.debug("Validation passed for object: {}", obj);
        return Mono.just(obj);
    }

    public static class ValidationError extends RuntimeException {
        private final ErrorResponse errorResponse;

        public ValidationError(ErrorResponse errorResponse) {
            super(errorResponse.getMessage());
            this.errorResponse = errorResponse;
        }

        public ErrorResponse getErrorResponse() {
            return errorResponse;
        }
    }
} 