package com.example.documentsearch.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldNameConstants;
import java.time.LocalDate;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "documents")
@FieldNameConstants  // This will add field name constants to the class
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "document_id")
    private Long documentId;

    @Column(name = "document_type", nullable = false)
    private String documentType;

    @Column(name = "section_name", nullable = false)
    private String sectionName;

    @Column(name = "document_size")
    private Double documentSize;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "enrolled_date", nullable = false)
    @Temporal(TemporalType.DATE)
    private LocalDate enrolledDate;
} 