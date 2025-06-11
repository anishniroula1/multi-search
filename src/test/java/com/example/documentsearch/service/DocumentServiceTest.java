package com.example.documentsearch.service;

import com.example.documentsearch.dto.DocumentSearchRequest;
import com.example.documentsearch.entity.Document;
import com.example.documentsearch.repository.DocumentRepository;
import com.example.documentsearch.specification.DocumentSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DocumentServiceTest {

    private DocumentRepository repository;
    private DocumentService service;

    @BeforeEach
    void setup() {
        repository = mock(DocumentRepository.class);
        service = new DocumentService(repository);
    }

    @Test
    void searchDocuments_shouldCallRepositoryWithCorrectSpec() {
        DocumentSearchRequest request = new DocumentSearchRequest();
        request.setDocumentType("A");
        request.setSectionNames(List.of("Affirmative"));

        Document document = new Document(1L, "A", "Affirmative", 2.5, 
            "Contract terms and conditions", LocalDate.of(2024, 3, 20));
        when(repository.findAll(any(Specification.class))).thenReturn(List.of(document));

        List<Document> result = service.searchDocuments(request);

        assertEquals(1, result.size());
        assertEquals("A", result.get(0).getDocumentType());
        assertEquals("Affirmative", result.get(0).getSectionName());

        ArgumentCaptor<Specification<Document>> captor = ArgumentCaptor.forClass(Specification.class);
        verify(repository, times(1)).findAll(captor.capture());
        assertNotNull(captor.getValue());
    }

    @Test
    void searchDocuments_withMultipleSections_shouldReturnMatchingDocuments() {
        DocumentSearchRequest request = new DocumentSearchRequest();
        request.setDocumentType("B");
        request.setSectionNames(List.of("Part B", "Supplement B"));

        Document doc1 = new Document(1L, "B", "Part B", 1.5, 
            "Part B content", LocalDate.of(2024, 1, 15));
        Document doc2 = new Document(2L, "B", "Supplement B", 3.0, 
            "Supplement content", LocalDate.of(2024, 2, 10));
        when(repository.findAll(any(Specification.class))).thenReturn(List.of(doc1, doc2));

        List<Document> result = service.searchDocuments(request);

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(d -> d.getSectionName().equals("Part B")));
        assertTrue(result.stream().anyMatch(d -> d.getSectionName().equals("Supplement B")));
    }

    @Test
    void getAllDocuments_shouldReturnAll() {
        Document doc1 = new Document(1L, "A", "Affirmative", 2.0, 
            "Document A content", LocalDate.of(2024, 1, 1));
        Document doc2 = new Document(2L, "B", "Part B", 3.5, 
            "Document B content", LocalDate.of(2024, 2, 1));
        when(repository.findAll()).thenReturn(List.of(doc1, doc2));

        List<Document> all = service.getAllDocuments();
        assertEquals(2, all.size());
        assertEquals("A", all.get(0).getDocumentType());
        assertEquals("B", all.get(1).getDocumentType());
    }

    @Test
    void searchDocuments_withNullRequest_shouldThrowException() {
        assertThrows(NullPointerException.class, () -> {
            service.searchDocuments(null);
        });
    }
} 