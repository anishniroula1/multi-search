package com.example.studentsearch.specification;

import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentSpecificationTest {

    @Test
    void build_WithAllCriteria_CreatesCompleteSpec() {
        // Setup
        StudentSearchRequest request = new StudentSearchRequest();
        request.setRank(1);
        request.setName("John");
        request.setCity("New York");
        request.setMajors(List.of("CS"));
        request.setGpaMin(3.0);
        request.setGpaMax(4.0);
        request.setEnrolledDateFrom(LocalDate.of(2023, 1, 1));
        request.setEnrolledDateTo(LocalDate.of(2023, 12, 31));

        // Execute
        Specification<Student> spec = StudentSpecification.build(request);

        // Verify
        assertNotNull(spec);
    }

    @Test
    void build_WithPartialCriteria_CreatesValidSpec() {
        // Setup
        StudentSearchRequest request = new StudentSearchRequest();
        request.setRank(1);
        request.setName("John");
        request.setGpaMin(3.5);

        // Execute
        Specification<Student> spec = StudentSpecification.build(request);

        // Verify
        assertNotNull(spec);
    }

    @Test
    void testSpecificationWithEmptyCriteria() {
        // Null request should throw NullPointerException
        assertThrows(NullPointerException.class, () -> {
            Specification<Student> spec = StudentSpecification.build(null);
            CriteriaBuilder cb = mock(CriteriaBuilder.class);
            CriteriaQuery<?> cq = mock(CriteriaQuery.class);
            Root<Student> root = mock(Root.class);
            spec.toPredicate(root, cq, cb);
        });

        // Empty request (all fields null)
        StudentSearchRequest emptyRequest = mock(StudentSearchRequest.class);
        when(emptyRequest.getRank()).thenReturn(null);
        when(emptyRequest.getName()).thenReturn(null);
        when(emptyRequest.getCity()).thenReturn(null);
        when(emptyRequest.getMajors()).thenReturn(null);
        when(emptyRequest.getGpaMin()).thenReturn(null);
        when(emptyRequest.getGpaMax()).thenReturn(null);
        when(emptyRequest.getEnrolledDateFrom()).thenReturn(null);
        when(emptyRequest.getEnrolledDateTo()).thenReturn(null);
        Specification<Student> spec = StudentSpecification.build(emptyRequest);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<?> cq = mock(CriteriaQuery.class);
        Root<Student> root = mock(Root.class);
        Predicate pred = spec.toPredicate(root, cq, cb);
        assertNull(pred, "Predicate should be null for empty criteria");
    }
}