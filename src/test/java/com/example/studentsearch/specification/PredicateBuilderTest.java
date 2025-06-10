package com.example.studentsearch.specification;

import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoSettings;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@MockitoSettings
class PredicateBuilderTest {

    @Mock
    private CriteriaBuilder cb;

    @Mock
    private Root<?> root;

    @Mock
    private Path<Object> path;

    @Test
    void addMethods_AddCorrectPredicates() {
        // Setup
        List<Predicate> predicates = new ArrayList<>();
        when(root.get(anyString())).thenReturn(path);
        
        PredicateBuilder builder = new PredicateBuilder(predicates, cb, root);
        
        // Execute & Verify
        builder.addEqualIfPresent("rank", 1);
        assertEquals(1, predicates.size());
        
        builder.addLikeIfPresent("name", "John");
        assertEquals(2, predicates.size());
        
        builder.addInIfPresent("major", List.of("CS"));
        assertEquals(3, predicates.size());
        
        builder.addBetweenIfPresent("gpa", 3.0, 4.0);
        assertEquals(4, predicates.size());
        
        builder.addDateRangeIfPresent(
            "enrolledDate", 
            LocalDate.of(2023, 1, 1), 
            LocalDate.of(2023, 12, 31)
        );
        assertEquals(5, predicates.size());
    }

    @Test
    void addMethods_WithNullValues_NoPredicatesAdded() {
        // Setup
        List<Predicate> predicates = new ArrayList<>();
        PredicateBuilder builder = new PredicateBuilder(predicates, cb, root);
        
        // Execute
        builder.addEqualIfPresent("rank", null);
        builder.addLikeIfPresent("name", null);
        builder.addInIfPresent("major", null);
        builder.addBetweenIfPresent("gpa", null, null);
        builder.addDateRangeIfPresent("enrolledDate", null, null);
        
        // Verify
        assertTrue(predicates.isEmpty());
    }
}