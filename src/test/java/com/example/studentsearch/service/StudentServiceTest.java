package com.example.studentsearch.service;

import com.example.studentsearch.dto.StudentSearchRequest;
import com.example.studentsearch.entity.Student;
import com.example.studentsearch.repository.StudentRepository;
import com.example.studentsearch.specification.StudentSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentServiceTest {

    private StudentRepository repository;
    private StudentService service;

    @BeforeEach
    void setup() {
        repository = mock(StudentRepository.class);
        service = new StudentService(repository);
    }

    @Test
    void searchStudents_shouldCallRepositoryWithCorrectSpec() {
        StudentSearchRequest request = new StudentSearchRequest();
        request.setRank(1);
        request.setName("John");

        Student student = new Student(1L, "John Smith", 1, "Math", "NYC", 3.8, java.time.LocalDate.now());
        when(repository.findAll(any(Specification.class))).thenReturn(List.of(student));

        List<Student> result = service.searchStudents(request);

        assertEquals(1, result.size());
        assertEquals("John Smith", result.get(0).getName());

        ArgumentCaptor<Specification<Student>> captor = ArgumentCaptor.forClass(Specification.class);
        verify(repository, times(1)).findAll(captor.capture());
        assertNotNull(captor.getValue());
    }

    @Test
    void getAllStudents_shouldReturnAll() {
        Student student1 = new Student(1L, "A", 1, "CS", "A", 3.0, java.time.LocalDate.now());
        Student student2 = new Student(2L, "B", 2, "Math", "B", 3.5, java.time.LocalDate.now());
        when(repository.findAll()).thenReturn(List.of(student1, student2));

        List<Student> all = service.getAllStudents();
        assertEquals(2, all.size());
        assertEquals("A", all.get(0).getName());
    }
}
