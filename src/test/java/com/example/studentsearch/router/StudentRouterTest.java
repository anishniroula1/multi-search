package com.example.studentsearch.router;

import com.example.studentsearch.handler.StudentHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StudentRouterTest {

    private StudentHandler handler;
    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        handler = mock(StudentHandler.class);
        // Mock handler methods to return a simple ServerResponse
        when(handler.searchStudents(any())).thenReturn(ServerResponse.ok().bodyValue("search"));
        when(handler.streamStudents(any())).thenReturn(ServerResponse.ok().bodyValue("all"));

        StudentRouter router = new StudentRouter();
        webTestClient = WebTestClient.bindToRouterFunction(router.studentRoutes(handler)).build();
    }

    @Test
    void postSearchStudents_routeCallsHandler() {
        webTestClient.post()
                .uri("/api/students/search")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{}")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("search");

        verify(handler, times(1)).searchStudents(any());
    }

    @Test
    void getAllStudents_routeCallsHandler() {
        webTestClient.get()
                .uri("/api/students/all")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("all");

        verify(handler, times(1)).streamStudents(any());
    }
} 