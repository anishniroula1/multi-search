package com.example.studentsearch.handler;

import com.example.studentsearch.dto.ErrorResponse;
import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import com.example.studentsearch.service.StudentService;
import com.example.studentsearch.validation.ObjectValidator;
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

class StudentHandlerTest {

    private StudentService service;
    private ObjectValidator validator;
    private StudentHandler handler;

    @BeforeEach
    void setup() {
        service = mock(StudentService.class);
        validator = mock(ObjectValidator.class);
        handler = new StudentHandler(service, validator);
    }

    @Test
    void searchStudents_successful() {
        StudentSearchRequest req = new StudentSearchRequest();
        req.setRank(1);
        req.setName("John");
        Student s = new Student(1L, "John Smith", 1, "CS", "NY", 3.5, LocalDate.now());
        when(validator.validate(any(StudentSearchRequest.class))).thenReturn(Mono.just(req));
        when(service.searchStudents(req)).thenReturn(List.of(s));

        // Build a fake ServerRequest with a body
        ServerRequest serverRequest = MockServerRequest.builder()
                .method(HttpMethod.POST)
                .uri(URI.create("/api/students/search"))
                .body(Mono.just(req));

        Mono<org.springframework.web.reactive.function.server.ServerResponse> responseMono = handler.searchStudents(serverRequest);

        StepVerifier.create(responseMono)
                .consumeNextWith(response -> {
                    assertEquals(MediaType.APPLICATION_JSON, response.headers().getContentType());
                })
                .verifyComplete();

        verify(validator, times(1)).validate(any(StudentSearchRequest.class));
        verify(service, times(1)).searchStudents(req);
    }

    @Test
    void searchStudents_validationError() {
        StudentSearchRequest req = new StudentSearchRequest();
        req.setRank(null); // missing required field

        ErrorResponse errorResponse = ErrorResponse.builder()
            .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
            .statusCode(HttpStatus.BAD_REQUEST.value())
            .message("Rank is required")
            .errors(Map.of("rank", "Rank is required"))
            .build();

        when(validator.validate(any(StudentSearchRequest.class)))
            .thenReturn(Mono.error(new ObjectValidator.ValidationError(errorResponse)));

        ServerRequest serverRequest = MockServerRequest.builder()
            .method(HttpMethod.POST)
            .uri(URI.create("/api/students/search"))
            .body(Mono.just(req));

        Mono<org.springframework.web.reactive.function.server.ServerResponse> responseMono = 
            handler.searchStudents(serverRequest);

        StepVerifier.create(responseMono)
            .expectError(ObjectValidator.ValidationError.class)
            .verify();
    }

    @Test
    void streamStudents_returnsAllStudents() {
        Student s1 = new Student(1L, "A", 1, "CS", "A", 3.0, LocalDate.now());
        Student s2 = new Student(2L, "B", 2, "Math", "B", 3.5, LocalDate.now());
        when(service.getAllStudents()).thenReturn(List.of(s1, s2));

        ServerRequest serverRequest = MockServerRequest.builder().method(HttpMethod.GET).uri(URI.create("/api/students/all")).build();
        Mono<org.springframework.web.reactive.function.server.ServerResponse> responseMono = handler.streamStudents(serverRequest);

        StepVerifier.create(responseMono)
                .consumeNextWith(response -> {
                    assertEquals(MediaType.TEXT_EVENT_STREAM, response.headers().getContentType());
                })
                .verifyComplete();
    }
}
