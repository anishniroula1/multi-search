package com.example.studentsearch.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "Request object for searching students")
public class StudentSearchRequest {
    @NotNull(message = "Rank is required")
    @Schema(description = "Student's rank (exact match)", example = "1")
    private Integer rank;

    @NotNull(message = "Name is required")
    @Schema(description = "Student's name (case-insensitive partial match)", example = "John")
    private String name;

    @Schema(description = "Student's city (case-insensitive partial match)", example = "New York")
    private String city;

    @Schema(description = "Student's major(s) - list of values for case-insensitive partial match", 
            example = "[\"Computer Science\", \"Mathematics\"]")
    private List<String> majors;

    @Schema(description = "Minimum GPA value (inclusive)", example = "3.0")
    private Double gpaMin;

    @Schema(description = "Maximum GPA value (inclusive)", example = "4.0")
    private Double gpaMax;

    @Schema(description = "Start date of enrollment range (inclusive)", example = "2023-01-01")
    private LocalDate enrolledDateFrom;

    @Schema(description = "End date of enrollment range (inclusive)", example = "2023-12-31")
    private LocalDate enrolledDateTo;
} 