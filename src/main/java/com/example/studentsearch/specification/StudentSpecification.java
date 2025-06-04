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

            // Required fields
            PredicateBuilder.addEqualIfPresent(predicates, cb, root.get("rank"), request.getRank());
            PredicateBuilder.addLikeIfPresent(predicates, cb, root.get("name"), request.getName());

            // Optional fields
            PredicateBuilder.addLikeIfPresent(predicates, cb, root.get("city"), request.getCity());
            PredicateBuilder.addInIfPresent(predicates, root.get("major"), request.getMajors());
            // Range fields
            PredicateBuilder.addBetweenIfPresent(predicates, cb, root.get("gpa"), 
                request.getGpaMin(), request.getGpaMax());
            
            PredicateBuilder.addDateRangeIfPresent(predicates, cb, root.get("enrolledDate"), 
                request.getEnrolledDateFrom(), request.getEnrolledDateTo());

            // Add order by rank
            query.orderBy(cb.asc(root.get("rank")));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
} 