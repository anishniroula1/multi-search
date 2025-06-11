package com.example.documentsearch.specification;

import jakarta.persistence.criteria.*;
import java.util.List;
import java.time.LocalDate;

public class PredicateBuilder {
    private final List<Predicate> predicates;
    private final CriteriaBuilder cb;
    private final Root<?> root;

    public PredicateBuilder(List<Predicate> predicates, CriteriaBuilder cb, Root<?> root) {
        this.predicates = predicates;
        this.cb = cb;
        this.root = root;
    }

    public <T> Path<T> get(String field) {
        return root.get(field);
    }

    public void addEqualIfPresent(String field, Object value) {
        if (value != null) {
            predicates.add(cb.equal(get(field), value));
        }
    }

    public void addLikeIfPresent(String field, String value) {
        if (value != null && !value.isEmpty()) {
            predicates.add(cb.like(cb.lower(get(field)), "%" + value.toLowerCase() + "%"));
        }
    }

    public void addInIfPresent(String field, List<String> values) {
        if (values != null && !values.isEmpty()) {
            predicates.add(get(field).in(values));
        }
    }

    public void addBetweenIfPresent(String field, Double min, Double max) {
        if (min != null && max != null) {
            predicates.add(cb.between(get(field), min, max));
        } else if (min != null) {
            predicates.add(cb.greaterThanOrEqualTo(get(field), min));
        } else if (max != null) {
            predicates.add(cb.lessThanOrEqualTo(get(field), max));
        }
    }

    public void addDateRangeIfPresent(String field, LocalDate from, LocalDate to) {
        if (from != null && to != null) {
            predicates.add(cb.between(get(field), from, to));
        } else if (from != null) {
            predicates.add(cb.greaterThanOrEqualTo(get(field), from));
        } else if (to != null) {
            predicates.add(cb.lessThanOrEqualTo(get(field), to));
        }
    }
} 