package com.example.documentsearch.service;

import com.example.documentsearch.dto.DocumentSearchRequest;
import com.example.documentsearch.entity.Document;
import com.example.documentsearch.repository.DocumentRepository;
import com.example.documentsearch.specification.DocumentSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DocumentService {
    private final DocumentRepository repository;

    public DocumentService(DocumentRepository repository) {
        this.repository = repository;
    }

    public List<Document> searchDocuments(DocumentSearchRequest request) {
        Specification<Document> spec = DocumentSpecification.build(request);
        return repository.findAll(spec);
    }

    public List<Document> getAllDocuments() {
        return repository.findAll();
    }
} 