package com.example.studentsearch.config;

import com.example.studentsearch.entity.Student;
import com.example.studentsearch.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@Configuration
public class DataInitializer {

    private static final String[] MAJORS = {
        "Computer Science", "Mathematics", "Physics", "Chemistry", "Biology",
        "Engineering", "Business", "Economics", "Psychology", "History"
    };

    private static final String[] CITIES = {
        "New York", "Los Angeles", "Chicago", "Houston", "Phoenix",
        "Philadelphia", "San Antonio", "San Diego", "Dallas", "San Jose"
    };

    private static final String[] FIRST_NAMES = {
        "John", "Emma", "Michael", "Sophia", "William",
        "Olivia", "James", "Ava", "Alexander", "Isabella"
    };

    private static final String[] LAST_NAMES = {
        "Smith", "Johnson", "Williams", "Brown", "Jones",
        "Garcia", "Miller", "Davis", "Rodriguez", "Martinez"
    };

    @Bean
    CommandLineRunner initData(StudentRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                Random random = new Random();
                List<Student> students = new java.util.ArrayList<>();

                // Generate 100 students
                for (int i = 1; i <= 100; i++) {
                    String firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
                    String lastName = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
                    
                    // Generate a random enrollment date between 2020 and 2024
                    int year = 2020 + random.nextInt(5);
                    int month = 1 + random.nextInt(12);
                    int day = 1 + random.nextInt(28); // Using 28 to avoid month length issues
                    LocalDate enrolledDate = LocalDate.of(year, month, day);

                    Student student = new Student(
                        null, // id will be generated
                        firstName + " " + lastName,
                        i, // rank from 1 to 100
                        MAJORS[random.nextInt(MAJORS.length)],
                        CITIES[random.nextInt(CITIES.length)],
                        2.0 + (random.nextDouble() * 2.0), // GPA between 2.0 and 4.0
                        enrolledDate
                    );
                    students.add(student);
                }

                repository.saveAll(students);
            }
        };
    }
} 