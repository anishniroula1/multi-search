package com.example.documentsearch.specification;

import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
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

    @Mock
    private Path<Double> doublePath;

    @Mock
    private Path<LocalDate> datePath;

    @Mock
    private Predicate predicate;

    @Test
    void addMethods_AddCorrectPredicates() {
        // Setup
        List<Predicate> predicates = new ArrayList<>();
        when(root.get(anyString())).thenReturn(path);
        
        PredicateBuilder builder = new PredicateBuilder(predicates, cb, root);
        
        // Execute & Verify
        builder.addEqualIfPresent("documentType", "A");
        assertEquals(1, predicates.size());
        
        builder.addLikeIfPresent("content", "contract");
        assertEquals(2, predicates.size());
        
        builder.addInIfPresent("sectionName", List.of("Affirmative"));
        assertEquals(3, predicates.size());
        
        builder.addBetweenIfPresent("documentSize", 1.0, 5.0);
        assertEquals(4, predicates.size());
        
        builder.addDateRangeIfPresent(
            "enrolledDate", 
            LocalDate.of(2024, 1, 1), 
            LocalDate.of(2024, 12, 31)
        );
        assertEquals(5, predicates.size());
    }

    @Test
    void addMethods_WithNullValues_NoPredicatesAdded() {
        // Setup
        List<Predicate> predicates = new ArrayList<>();
        PredicateBuilder builder = new PredicateBuilder(predicates, cb, root);
        
        // Execute
        builder.addEqualIfPresent("documentType", null);
        builder.addLikeIfPresent("content", null);
        builder.addInIfPresent("sectionName", null);
        builder.addBetweenIfPresent("documentSize", null, null);
        builder.addDateRangeIfPresent("enrolledDate", null, null);
        
        // Verify
        assertTrue(predicates.isEmpty());
    }

    @Test
    void addBetweenIfPresent_withOnlyMin_addsGreaterThanOrEqualToPredicate() {
        List<Predicate> predicates = new ArrayList<>();
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Root<?> root = mock(Root.class);
        Path<Double> doublePath = mock(Path.class);
        Predicate predicate = mock(Predicate.class);
        PredicateBuilder builder = new PredicateBuilder(predicates, cb, root);

        String field = "documentSize";
        Double min = 2.5;
        when(root.get(field)).thenReturn((Path)doublePath);
        when(cb.greaterThanOrEqualTo(any(), eq(min))).thenReturn(predicate);
        builder.addBetweenIfPresent(field, min, null);
        assertEquals(1, predicates.size());
        assertEquals(predicate, predicates.get(0));
        verify(cb).greaterThanOrEqualTo(any(), eq(min));
    }

    @Test
    void addBetweenIfPresent_withOnlyMax_addsLessThanOrEqualToPredicate() {
        List<Predicate> predicates = new ArrayList<>();
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Root<?> root = mock(Root.class);
        Path<Double> doublePath = mock(Path.class);
        Predicate predicate = mock(Predicate.class);
        PredicateBuilder builder = new PredicateBuilder(predicates, cb, root);

        String field = "documentSize";
        Double max = 3.5;
        when(root.get(field)).thenReturn((Path)doublePath);
        when(cb.lessThanOrEqualTo(any(), eq(max))).thenReturn(predicate);
        builder.addBetweenIfPresent(field, null, max);
        assertEquals(1, predicates.size());
        assertEquals(predicate, predicates.get(0));
        verify(cb).lessThanOrEqualTo(any(), eq(max));
    }

    @Test
    void addBetweenIfPresent_withBothNull_addsNoPredicate() {
        List<Predicate> predicates = new ArrayList<>();
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Root<?> root = mock(Root.class);
        PredicateBuilder builder = new PredicateBuilder(predicates, cb, root);

        String field = "documentSize";
        builder.addBetweenIfPresent(field, null, null);
        assertTrue(predicates.isEmpty());
        verify(cb, never()).between((Expression<Double>) any(), (Double) any(), (Double) any());
        verify(cb, never()).greaterThanOrEqualTo((Expression<Double>) any(), (Double) any());
        verify(cb, never()).lessThanOrEqualTo((Expression<Double>) any(), (Double) any());
    }

    @Test
    void addDateRangeIfPresent_withOnlyFrom_addsGreaterThanOrEqualToPredicate() {
        List<Predicate> predicates = new ArrayList<>();
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Root<?> root = mock(Root.class);
        Path<LocalDate> datePath = mock(Path.class);
        Predicate predicate = mock(Predicate.class);
        PredicateBuilder builder = new PredicateBuilder(predicates, cb, root);

        String field = "enrolledDate";
        LocalDate from = LocalDate.of(2024, 1, 1);
        when(root.get(field)).thenReturn((Path)datePath);
        when(cb.greaterThanOrEqualTo(any(), eq(from))).thenReturn(predicate);
        builder.addDateRangeIfPresent(field, from, null);
        assertEquals(1, predicates.size());
        assertEquals(predicate, predicates.get(0));
        verify(cb).greaterThanOrEqualTo(any(), eq(from));
    }

    @Test
    void addDateRangeIfPresent_withOnlyTo_addsLessThanOrEqualToPredicate() {
        List<Predicate> predicates = new ArrayList<>();
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Root<?> root = mock(Root.class);
        Path<LocalDate> datePath = mock(Path.class);
        Predicate predicate = mock(Predicate.class);
        PredicateBuilder builder = new PredicateBuilder(predicates, cb, root);

        String field = "enrolledDate";
        LocalDate to = LocalDate.of(2024, 12, 31);
        when(root.get(field)).thenReturn((Path)datePath);
        when(cb.lessThanOrEqualTo(any(), eq(to))).thenReturn(predicate);
        builder.addDateRangeIfPresent(field, null, to);
        assertEquals(1, predicates.size());
        assertEquals(predicate, predicates.get(0));
        verify(cb).lessThanOrEqualTo(any(), eq(to));
    }

    @Test
    void addDateRangeIfPresent_withBothNull_addsNoPredicate() {
        List<Predicate> predicates = new ArrayList<>();
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Root<?> root = mock(Root.class);
        PredicateBuilder builder = new PredicateBuilder(predicates, cb, root);

        String field = "enrolledDate";
        builder.addDateRangeIfPresent(field, null, null);
        assertTrue(predicates.isEmpty());
        verify(cb, never()).between((Expression<Double>) any(), (Double) any(), (Double) any());
        verify(cb, never()).greaterThanOrEqualTo((Expression<Double>) any(), (Double) any());
        verify(cb, never()).lessThanOrEqualTo((Expression<Double>) any(), (Double) any());
    }
} 