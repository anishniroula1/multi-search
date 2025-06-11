package com.example.documentsearch.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "Request object for searching documents")
public class DocumentSearchRequest {
    
    @Schema(description = "Document ID for exact match", example = "1")
    private Long documentId;

    @NotBlank(message = "Document type is required")
    @Schema(description = "Document type (A, B, C)", example = "A")
    private String documentType;

    @NotEmpty(message = "At least one section name is required")
    @Schema(description = "List of section names to search for", 
            example = "[\"Affirmative\", \"Part B\", \"Supplement B\"]")
    private List<String> sectionNames;

    @Schema(description = "Document size in MB", example = "2.5")
    private Double documentSize;

    @Schema(description = "Content to search within documents", example = "contract terms")
    private String content;

    @Schema(description = "Enrollment date for exact match", example = "2024-03-20")
    private LocalDate enrolledDate;
} 