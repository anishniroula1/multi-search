package com.example.documentsearch.specification;

import com.example.documentsearch.dto.DocumentSearchRequest;
import com.example.documentsearch.entity.Document;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.*;
import java.util.*;

public class DocumentSpecification {
    private DocumentSpecification() {} // Prevent instantiation

    public static Specification<Document> build(DocumentSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            PredicateBuilder builder = new PredicateBuilder(predicates, cb, root);

            // Required fields
            builder.addEqualIfPresent(Document.Fields.documentType, request.getDocumentType());
            builder.addInIfPresent(Document.Fields.sectionName, request.getSectionNames());

            // Optional fields
            builder.addEqualIfPresent(Document.Fields.documentId, request.getDocumentId());
            builder.addEqualIfPresent(Document.Fields.documentSize, request.getDocumentSize());
            builder.addLikeIfPresent(Document.Fields.content, request.getContent());
            builder.addEqualIfPresent(Document.Fields.enrolledDate, request.getEnrolledDate());

            // Add order by document type and section name
            query.orderBy(
                cb.asc(root.get(Document.Fields.documentType)),
                cb.asc(root.get(Document.Fields.sectionName))
            );

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
} 