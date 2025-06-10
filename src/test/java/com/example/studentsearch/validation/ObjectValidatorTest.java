package com.example.studentsearch.validation;

import com.example.studentsearch.dto.StudentSearchRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Path;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Collections;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ObjectValidatorTest {

    @Mock
    private Validator validator;
    
    @Mock
    private ConstraintViolation<Object> violation;
    
    @InjectMocks
    private ObjectValidator objectValidator;

    @Test
    void validate_ValidObject_ReturnsObject() {
        // Setup
        StudentSearchRequest request = new StudentSearchRequest();
        when(validator.validate(any())).thenReturn(Collections.emptySet());
        
        // Execute
        Mono<StudentSearchRequest> result = objectValidator.validate(request);
        
        // Verify
        StepVerifier.create(result)
                .expectNext(request)
                .verifyComplete();
    }

    @Test
    void validate_InvalidObject_ReturnsError() {
        // Setup
        StudentSearchRequest request = new StudentSearchRequest();
        Path path = mock(Path.class);
        when(path.toString()).thenReturn("name");
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("Name required");
        when(validator.validate(any())).thenReturn(Set.of(violation));
        
        // Execute
        Mono<StudentSearchRequest> result = objectValidator.validate(request);
        
        // Verify
        StepVerifier.create(result)
                .expectErrorMatches(ex -> 
                    ex instanceof ObjectValidator.ValidationError &&
                    ((ObjectValidator.ValidationError) ex).getErrorResponse().getErrors().containsKey("name")
                )
                .verify();
    }
}