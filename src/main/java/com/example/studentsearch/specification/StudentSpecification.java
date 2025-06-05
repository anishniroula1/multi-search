package com.example.studentsearch.specification;

import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.*;
import java.util.*;

public class StudentSpecification {
    private StudentSpecification() {} // Prevent instantiation

    public static Specification<Student> build(StudentSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            PredicateBuilder builder = new PredicateBuilder(predicates, cb, root);

            // Required fields
            builder.addEqualIfPresent(Student.Fields.rank, request.getRank());
            builder.addLikeIfPresent(Student.Fields.name, request.getName());

            // Optional fields
            builder.addLikeIfPresent(Student.Fields.city, request.getCity());
            builder.addInIfPresent(Student.Fields.major, request.getMajors());

            // Range fields
            builder.addBetweenIfPresent(Student.Fields.gpa, 
                request.getGpaMin(), request.getGpaMax());
            
            builder.addDateRangeIfPresent(Student.Fields.enrolledDate, 
                request.getEnrolledDateFrom(), request.getEnrolledDateTo());

            // Add order by rank
            query.orderBy(cb.asc(root.get(Student.Fields.rank)));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
} 