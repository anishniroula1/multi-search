package com.example.documentsearch.validation;

import com.example.documentsearch.dto.DocumentSearchRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Path;
import jakarta.validation.Validator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ObjectValidatorTest {

    @Mock
    private Validator validator;
    
    @Mock
    private ObjectMapper objectMapper;
    
    @Mock
    private ConstraintViolation<Object> violation;
    
    @InjectMocks
    private ObjectValidator objectValidator;

    @Test
    void validate_ValidObject_ReturnsObject() {
        // Setup
        DocumentSearchRequest request = new DocumentSearchRequest();
        request.setDocumentType("A");
        request.setSectionNames(List.of("Affirmative"));
        when(validator.validate(any())).thenReturn(Collections.emptySet());
        
        // Execute
        Mono<DocumentSearchRequest> result = objectValidator.validate(request);
        
        // Verify
        StepVerifier.create(result)
                .expectNext(request)
                .verifyComplete();
    }

    @Test
    void validate_MissingDocumentType_ReturnsError() {
        // Setup
        DocumentSearchRequest request = new DocumentSearchRequest();
        request.setSectionNames(List.of("Affirmative"));
        // documentType is missing
        
        Path path = mock(Path.class);
        when(path.toString()).thenReturn("documentType");
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("Document type is required");
        when(validator.validate(any())).thenReturn(Set.of(violation));
        
        // Execute
        Mono<DocumentSearchRequest> result = objectValidator.validate(request);
        
        // Verify
        StepVerifier.create(result)
                .expectErrorMatches(ex -> 
                    ex instanceof ObjectValidator.ValidationError &&
                    ((ObjectValidator.ValidationError) ex).getErrorResponse().getErrors().containsKey("documentType")
                )
                .verify();
    }

    @Test
    void validate_EmptySectionNames_ReturnsError() {
        // Setup
        DocumentSearchRequest request = new DocumentSearchRequest();
        request.setDocumentType("A");
        request.setSectionNames(List.of()); // empty list
        
        Path path = mock(Path.class);
        when(path.toString()).thenReturn("sectionNames");
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("At least one section name is required");
        when(validator.validate(any())).thenReturn(Set.of(violation));
        
        // Execute
        Mono<DocumentSearchRequest> result = objectValidator.validate(request);
        
        // Verify
        StepVerifier.create(result)
                .expectErrorMatches(ex -> 
                    ex instanceof ObjectValidator.ValidationError &&
                    ((ObjectValidator.ValidationError) ex).getErrorResponse().getErrors().containsKey("sectionNames")
                )
                .verify();
    }

    @Test
    void validate_MultipleViolations_ReturnsAllErrors() {
        // Setup
        DocumentSearchRequest request = new DocumentSearchRequest();
        // Both required fields are missing
        
        ConstraintViolation<Object> violation1 = mock(ConstraintViolation.class);
        ConstraintViolation<Object> violation2 = mock(ConstraintViolation.class);
        
        Path path1 = mock(Path.class);
        Path path2 = mock(Path.class);
        when(path1.toString()).thenReturn("documentType");
        when(path2.toString()).thenReturn("sectionNames");
        
        when(violation1.getPropertyPath()).thenReturn(path1);
        when(violation1.getMessage()).thenReturn("Document type is required");
        when(violation2.getPropertyPath()).thenReturn(path2);
        when(violation2.getMessage()).thenReturn("At least one section name is required");
        
        when(validator.validate(any())).thenReturn(Set.of(violation1, violation2));
        
        // Execute
        Mono<DocumentSearchRequest> result = objectValidator.validate(request);
        
        // Verify
        StepVerifier.create(result)
                .expectErrorMatches(ex -> {
                    if (ex instanceof ObjectValidator.ValidationError validationError) {
                        var errors = validationError.getErrorResponse().getErrors();
                        return errors.containsKey("documentType") && errors.containsKey("sectionNames");
                    }
                    return false;
                })
                .verify();
    }
} 