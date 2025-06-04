package com.example.studentsearch.controller;

import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import com.example.studentsearch.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Student Search", description = "APIs for searching students")
public class StudentController {
    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping("/search")
    @Operation(summary = "Search students", description = "Search students based on various criteria. Rank is required, other fields are optional.")
    public ResponseEntity<List<Student>> search(@Valid @RequestBody StudentSearchRequest request) {
        return ResponseEntity.ok(service.searchStudents(request));
    }
} 