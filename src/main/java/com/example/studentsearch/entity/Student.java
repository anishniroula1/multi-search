package com.example.studentsearch.entity;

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
@Table(name = "students")
@FieldNameConstants  // This will add field name constants to the class
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer rank;

    @Column(nullable = false)
    private String major;

    private String city;
    private Double gpa;

    @Column(name = "enrolled_date", nullable = false)
    @Temporal(TemporalType.DATE)
    private LocalDate enrolledDate;
} 