package com.example.studentsearch.specification;

import jakarta.persistence.criteria.*;
import java.util.*;
import java.time.LocalDate;
import org.springframework.util.StringUtils;

public class PredicateBuilder {
    private PredicateBuilder() {} // Prevent instantiation

    public static <T> void addEqualIfPresent(List<Predicate> predicates, CriteriaBuilder cb, Path<T> path, T value) {
        if (value != null) {
            predicates.add(cb.equal(path, value));
        }
    }

    public static void addLikeIfPresent(List<Predicate> predicates, CriteriaBuilder cb, Path<String> path, String value) {
        if (StringUtils.hasText(value)) {
            predicates.add(cb.like(cb.lower(path), "%" + value.toLowerCase() + "%"));
        }
    }

    public static <T> void addInIfPresent(List<Predicate> predicates, Path<T> path, Collection<T> values) {
        if (values != null && !values.isEmpty()) {
            predicates.add(path.in(values));
        }
    }

    public static void addBetweenIfPresent(List<Predicate> predicates, CriteriaBuilder cb, Path<Double> path, Double min, Double max) {
        if (min != null && max != null) {
            predicates.add(cb.between(path, min, max));
        } else if (min != null) {
            predicates.add(cb.greaterThanOrEqualTo(path, min));
        } else if (max != null) {
            predicates.add(cb.lessThanOrEqualTo(path, max));
        }
    }

    public static void addDateRangeIfPresent(List<Predicate> predicates, CriteriaBuilder cb, Path<LocalDate> path, LocalDate from, LocalDate to) {
        if (from != null && to != null) {
            predicates.add(cb.between(path, from, to));
        } else if (from != null) {
            predicates.add(cb.greaterThanOrEqualTo(path, from));
        } else if (to != null) {
            predicates.add(cb.lessThanOrEqualTo(path, to));
        }
    }
} 