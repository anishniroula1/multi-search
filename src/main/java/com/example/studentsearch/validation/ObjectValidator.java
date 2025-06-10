package com.example.studentsearch.validation;

import jakarta.validation.Validator;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
public class ObjectValidator {
    private final Validator validator;

    public ObjectValidator(Validator validator) {
        this.validator = validator;
    }

    public <T> Mono<T> validate(T obj) {
        Set<?> violations = validator.validate(obj);
        if (!violations.isEmpty()) {
            Map<String, String> errors = new HashMap<>();
            violations.forEach(violation -> {
                jakarta.validation.ConstraintViolation<?> cv = 
                    (jakarta.validation.ConstraintViolation<?>) violation;
                errors.put(cv.getPropertyPath().toString(), cv.getMessage());
            });
            return Mono.error(new ValidationException(errors));
        }
        return Mono.just(obj);
    }
}