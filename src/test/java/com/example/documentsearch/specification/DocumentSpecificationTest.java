package com.example.documentsearch.specification;

import com.example.documentsearch.dto.DocumentSearchRequest;
import com.example.documentsearch.entity.Document;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Path;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DocumentSpecificationTest {

    @Test
    void build_WithAllCriteria_CreatesCompleteSpec() {
        // Setup
        DocumentSearchRequest request = new DocumentSearchRequest();
        request.setDocumentId(1L);
        request.setDocumentType("A");
        request.setSectionNames(List.of("Affirmative", "Part B"));
        request.setDocumentSize(2.5);
        request.setContent("contract terms");
        request.setEnrolledDate(LocalDate.of(2024, 3, 20));

        // Execute
        Specification<Document> spec = DocumentSpecification.build(request);

        // Verify
        assertNotNull(spec);
    }

    @Test
    void build_WithRequiredFieldsOnly_CreatesValidSpec() {
        // Setup
        DocumentSearchRequest request = new DocumentSearchRequest();
        request.setDocumentType("A");
        request.setSectionNames(List.of("Affirmative"));

        // Execute
        Specification<Document> spec = DocumentSpecification.build(request);

        // Verify
        assertNotNull(spec);
    }

    @Test
    void build_WithNullDocumentType_ThrowsException() {
        // Setup
        DocumentSearchRequest request = new DocumentSearchRequest();
        request.setSectionNames(List.of("Affirmative"));
        // documentType is null

        // Execute & Verify
        assertThrows(IllegalArgumentException.class, () -> {
            DocumentSpecification.build(request);
        }, "Should throw exception when documentType is null");
    }

    @Test
    void build_WithEmptyDocumentType_ThrowsException() {
        // Setup
        DocumentSearchRequest request = new DocumentSearchRequest();
        request.setDocumentType("   "); // Empty/whitespace
        request.setSectionNames(List.of("Affirmative"));

        // Execute & Verify
        assertThrows(IllegalArgumentException.class, () -> {
            DocumentSpecification.build(request);
        }, "Should throw exception when documentType is empty");
    }

    @Test
    void build_WithNullSectionNames_ThrowsException() {
        // Setup
        DocumentSearchRequest request = new DocumentSearchRequest();
        request.setDocumentType("A");
        // sectionNames is null

        // Execute & Verify
        assertThrows(IllegalArgumentException.class, () -> {
            DocumentSpecification.build(request);
        }, "Should throw exception when sectionNames is null");
    }

    @Test
    void build_WithEmptySectionNames_ThrowsException() {
        // Setup
        DocumentSearchRequest request = new DocumentSearchRequest();
        request.setDocumentType("A");
        request.setSectionNames(List.of()); // Empty list

        // Execute & Verify
        assertThrows(IllegalArgumentException.class, () -> {
            DocumentSpecification.build(request);
        }, "Should throw exception when sectionNames is empty");
    }

    @Test
    void build_WithNullRequest_ThrowsException() {
        // Execute & Verify
        assertThrows(NullPointerException.class, () -> {
            DocumentSpecification.build(null);
        }, "Should throw exception when request is null");
    }

    @Test
    void build_SpecificationCreatesCorrectPredicates() {
        // Setup
        DocumentSearchRequest request = new DocumentSearchRequest();
        request.setDocumentType("A");
        request.setSectionNames(List.of("Affirmative"));
        request.setDocumentId(1L);
        request.setContent("test content");

        // Mock criteria objects
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<?> cq = mock(CriteriaQuery.class);
        Root<Document> root = mock(Root.class);
        
        // Mock paths that will be returned by root.get()
        Path<Object> mockPath = mock(Path.class);
        
        when(root.get(anyString())).thenReturn(mockPath);
        
        // Mock the predicates
        Predicate mockPredicate = mock(Predicate.class);
        when(cb.equal(any(), any())).thenReturn(mockPredicate);
        when(cb.like(any(jakarta.persistence.criteria.Expression.class), anyString())).thenReturn(mockPredicate);
        when(mockPath.in(any(List.class))).thenReturn(mockPredicate);
        when(cb.lower(any(jakarta.persistence.criteria.Expression.class))).thenReturn(mock(jakarta.persistence.criteria.Expression.class));
        when(cb.and(any(Predicate[].class))).thenReturn(mockPredicate);
        when(cb.asc(any())).thenReturn(mock(jakarta.persistence.criteria.Order.class));

        // Execute
        Specification<Document> spec = DocumentSpecification.build(request);
        Predicate predicate = spec.toPredicate(root, cq, cb);

        // Verify
        assertNotNull(predicate);
        verify(cb).and(any(Predicate[].class));
    }
} 