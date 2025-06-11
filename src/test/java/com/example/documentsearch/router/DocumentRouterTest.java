package com.example.documentsearch.router;

import com.example.documentsearch.handler.DocumentHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DocumentRouterTest {

    private DocumentHandler handler;
    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        handler = mock(DocumentHandler.class);
        // Mock handler methods to return a simple ServerResponse
        when(handler.searchDocuments(any())).thenReturn(ServerResponse.ok().bodyValue("search"));
        when(handler.streamDocuments(any())).thenReturn(ServerResponse.ok().bodyValue("all"));

        DocumentRouter router = new DocumentRouter();
        webTestClient = WebTestClient.bindToRouterFunction(router.documentRoutes(handler)).build();
    }

    @Test
    void postSearchDocuments_routeCallsHandler() {
        webTestClient.post()
                .uri("/api/documents/search")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"documentType\":\"A\",\"sectionNames\":[\"Affirmative\"]}")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("search");

        verify(handler, times(1)).searchDocuments(any());
    }

    @Test
    void getAllDocuments_routeCallsHandler() {
        webTestClient.get()
                .uri("/api/documents/all")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("all");

        verify(handler, times(1)).streamDocuments(any());
    }

    @Test
    void searchDocuments_withValidComplexRequest() {
        String requestBody = """
            {
                "documentId": 1,
                "documentType": "B",
                "sectionNames": ["Part B", "Supplement B"],
                "documentSize": 2.5,
                "content": "contract terms",
                "enrolledDate": "2024-03-20"
            }
            """;

        webTestClient.post()
                .uri("/api/documents/search")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("search");

        verify(handler, times(1)).searchDocuments(any());
    }
    
    @Test
    void searchDocuments_withMinimalValidRequest() {
        String requestBody = """
            {
                "documentType": "C",
                "sectionNames": ["Affirmative"]
            }
            """;

        webTestClient.post()
                .uri("/api/documents/search")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("search");

        verify(handler, times(1)).searchDocuments(any());
    }
} 