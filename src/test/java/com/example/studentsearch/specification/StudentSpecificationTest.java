package com.example.studentsearch.specification;

import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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
}