package com.example.studentsearch.service;

import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import com.example.studentsearch.repository.StudentRepository;
import com.example.studentsearch.specification.StudentSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> searchStudents(StudentSearchRequest request) {
        return repository.findAll(StudentSpecification.build(request));
    }
} 