package com.example.studentsearch.aspect;

import com.example.studentsearch.annotation.Validate;
import com.example.studentsearch.dto.StudentSearchRequest;
import jakarta.validation.Validator;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Aspect
@Component
public class ValidationAspect {
    private static final Logger log = LoggerFactory.getLogger(ValidationAspect.class);
    private final Validator validator;

    public ValidationAspect(Validator validator) {
        this.validator = validator;
    }

    @Around("@annotation(validate)")
    public Object validate(ProceedingJoinPoint joinPoint, Validate validate) throws Throwable {
        log.debug("Validation aspect triggered for method: {}", joinPoint.getSignature().getName());
        
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg instanceof ServerRequest request) {
                return request.bodyToMono(StudentSearchRequest.class)
                    .flatMap(body -> {
                        log.debug("Validating request body: {}", body);
                        Set<?> violations = validator.validate(body);
                        
                        if (!violations.isEmpty()) {
                            log.debug("Validation violations found: {}", violations);
                            Map<String, String> errors = new HashMap<>();
                            violations.forEach(violation -> {
                                jakarta.validation.ConstraintViolation<?> cv = 
                                    (jakarta.validation.ConstraintViolation<?>) violation;
                                errors.put(cv.getPropertyPath().toString(), cv.getMessage());
                            });
                            return ServerResponse.status(HttpStatus.BAD_REQUEST)
                                .bodyValue(errors);
                        }
                        
                        log.debug("Validation passed, proceeding with request");
                        try {
                            return (Mono<ServerResponse>) joinPoint.proceed();
                        } catch (Throwable e) {
                            log.error("Error processing request", e);
                            return Mono.error(e);
                        }
                    });
            }
        }
        return joinPoint.proceed();
    }
} 