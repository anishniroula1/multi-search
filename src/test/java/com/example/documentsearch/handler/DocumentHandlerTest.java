package com.example.documentsearch.handler;

import com.example.documentsearch.dto.ErrorResponse;
import com.example.documentsearch.dto.DocumentSearchRequest;
import com.example.documentsearch.entity.Document;
import com.example.documentsearch.service.DocumentService;
import com.example.documentsearch.validation.ObjectValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.reactive.function.server.MockServerRequest;
import org.springframework.web.reactive.function.server.ServerRequest;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DocumentHandlerTest {

    private DocumentService service;
    private ObjectValidator validator;
    private DocumentHandler handler;

    @BeforeEach
    void setup() {
        service = mock(DocumentService.class);
        validator = mock(ObjectValidator.class);
        handler = new DocumentHandler(service, validator);
    }

    @Test
    void searchDocuments_successful() {
        DocumentSearchRequest req = new DocumentSearchRequest();
        req.setDocumentType("A");
        req.setSectionNames(List.of("Affirmative"));
        
        Document doc = new Document(1L, "A", "Affirmative", 2.5, 
            "Contract terms", LocalDate.of(2024, 3, 20));
        when(validator.validate(any(DocumentSearchRequest.class))).thenReturn(Mono.just(req));
        when(service.searchDocuments(req)).thenReturn(List.of(doc));

        // Build a fake ServerRequest with a body
        ServerRequest serverRequest = MockServerRequest.builder()
                .method(HttpMethod.POST)
                .uri(URI.create("/api/documents/search"))
                .body(Mono.just(req));

        Mono<org.springframework.web.reactive.function.server.ServerResponse> responseMono = 
            handler.searchDocuments(serverRequest);

        StepVerifier.create(responseMono)
                .consumeNextWith(response -> {
                    assertEquals(MediaType.APPLICATION_JSON, response.headers().getContentType());
                })
                .verifyComplete();

        verify(validator, times(1)).validate(any(DocumentSearchRequest.class));
        verify(service, times(1)).searchDocuments(req);
    }

    @Test
    void searchDocuments_validationError_missingDocumentType() {
        DocumentSearchRequest req = new DocumentSearchRequest();
        req.setSectionNames(List.of("Affirmative"));
        // documentType is missing

        ErrorResponse errorResponse = ErrorResponse.builder()
            .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
            .statusCode(HttpStatus.BAD_REQUEST.value())
            .message("Document type is required")
            .errors(Map.of("documentType", "Document type is required"))
            .build();

        when(validator.validate(any(DocumentSearchRequest.class)))
            .thenReturn(Mono.error(new ObjectValidator.ValidationError(errorResponse)));

        ServerRequest serverRequest = MockServerRequest.builder()
            .method(HttpMethod.POST)
            .uri(URI.create("/api/documents/search"))
            .body(Mono.just(req));

        Mono<org.springframework.web.reactive.function.server.ServerResponse> responseMono = 
            handler.searchDocuments(serverRequest);

        StepVerifier.create(responseMono)
            .expectError(ObjectValidator.ValidationError.class)
            .verify();
    }

    @Test
    void searchDocuments_validationError_emptySectionNames() {
        DocumentSearchRequest req = new DocumentSearchRequest();
        req.setDocumentType("A");
        req.setSectionNames(List.of()); // empty list

        ErrorResponse errorResponse = ErrorResponse.builder()
            .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
            .statusCode(HttpStatus.BAD_REQUEST.value())
            .message("At least one section name is required")
            .errors(Map.of("sectionNames", "At least one section name is required"))
            .build();

        when(validator.validate(any(DocumentSearchRequest.class)))
            .thenReturn(Mono.error(new ObjectValidator.ValidationError(errorResponse)));

        ServerRequest serverRequest = MockServerRequest.builder()
            .method(HttpMethod.POST)
            .uri(URI.create("/api/documents/search"))
            .body(Mono.just(req));

        Mono<org.springframework.web.reactive.function.server.ServerResponse> responseMono = 
            handler.searchDocuments(serverRequest);

        StepVerifier.create(responseMono)
            .expectError(ObjectValidator.ValidationError.class)
            .verify();
    }

    @Test
    void streamDocuments_returnsAllDocuments() {
        Document doc1 = new Document(1L, "A", "Affirmative", 2.0, 
            "Document A content", LocalDate.of(2024, 1, 1));
        Document doc2 = new Document(2L, "B", "Part B", 3.5, 
            "Document B content", LocalDate.of(2024, 2, 1));
        when(service.getAllDocuments()).thenReturn(List.of(doc1, doc2));

        ServerRequest serverRequest = MockServerRequest.builder()
            .method(HttpMethod.GET)
            .uri(URI.create("/api/documents/all"))
            .build();
            
        Mono<org.springframework.web.reactive.function.server.ServerResponse> responseMono = 
            handler.streamDocuments(serverRequest);

        StepVerifier.create(responseMono)
                .consumeNextWith(response -> {
                    assertEquals(MediaType.TEXT_EVENT_STREAM, response.headers().getContentType());
                })
                .verifyComplete();
    }

    @Test
    void searchDocuments_withMultipleFields_successful() {
        DocumentSearchRequest req = new DocumentSearchRequest();
        req.setDocumentType("B");
        req.setSectionNames(List.of("Part B", "Supplement B"));
        req.setDocumentSize(2.5);
        req.setContent("contract");
        
        Document doc = new Document(1L, "B", "Part B", 2.5, 
            "Contract details", LocalDate.of(2024, 3, 15));
        when(validator.validate(any(DocumentSearchRequest.class))).thenReturn(Mono.just(req));
        when(service.searchDocuments(req)).thenReturn(List.of(doc));

        ServerRequest serverRequest = MockServerRequest.builder()
                .method(HttpMethod.POST)
                .uri(URI.create("/api/documents/search"))
                .body(Mono.just(req));

        Mono<org.springframework.web.reactive.function.server.ServerResponse> responseMono = 
            handler.searchDocuments(serverRequest);

        StepVerifier.create(responseMono)
                .consumeNextWith(response -> {
                    assertEquals(MediaType.APPLICATION_JSON, response.headers().getContentType());
                })
                .verifyComplete();

        verify(validator, times(1)).validate(any(DocumentSearchRequest.class));
        verify(service, times(1)).searchDocuments(req);
    }
} 