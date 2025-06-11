package com.example.documentsearch.config;

import com.example.documentsearch.entity.Document;
import com.example.documentsearch.repository.DocumentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(DocumentRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                List<Document> documents = Arrays.asList(
                    // Type A Documents
                    new Document(null, "A", "Affirmative", 2.5, 
                        "Affirmative action policy document with comprehensive guidelines for implementation.", 
                        LocalDate.of(2024, 1, 15)),
                    new Document(null, "A", "Part B", 1.8, 
                        "Part B documentation covering procedural requirements and compliance standards.", 
                        LocalDate.of(2024, 1, 20)),
                    new Document(null, "A", "Supplement B", 3.2, 
                        "Supplementary documentation for Part B with additional technical specifications.", 
                        LocalDate.of(2024, 2, 1)),
                        
                    // Type B Documents
                    new Document(null, "B", "Affirmative", 4.1, 
                        "Type B affirmative guidelines with detailed implementation strategies.", 
                        LocalDate.of(2024, 2, 10)),
                    new Document(null, "B", "Part B", 2.9, 
                        "Part B technical documentation with operational procedures and best practices.", 
                        LocalDate.of(2024, 2, 15)),
                    new Document(null, "B", "Supplement B", 1.5, 
                        "Additional supplementary material for Type B Part B documentation.", 
                        LocalDate.of(2024, 2, 25)),
                        
                    // Type C Documents
                    new Document(null, "C", "Affirmative", 3.7, 
                        "Type C affirmative action documentation with policy updates and revisions.", 
                        LocalDate.of(2024, 3, 1)),
                    new Document(null, "C", "Part B", 2.3, 
                        "Part B compliance documentation for Type C with regulatory requirements.", 
                        LocalDate.of(2024, 3, 10)),
                    new Document(null, "C", "Supplement B", 4.5, 
                        "Comprehensive supplementary documentation for Type C Part B with extended guidelines.", 
                        LocalDate.of(2024, 3, 15)),
                        
                    // Additional mixed documents
                    new Document(null, "A", "Affirmative", 1.9, 
                        "Updated affirmative action policy document with recent amendments and clarifications.", 
                        LocalDate.of(2024, 3, 20)),
                    new Document(null, "B", "Part B", 3.8, 
                        "Enhanced Part B documentation with advanced technical specifications and examples.", 
                        LocalDate.of(2024, 3, 25)),
                    new Document(null, "C", "Supplement B", 2.1, 
                        "Revised supplementary documentation with updated compliance requirements.", 
                        LocalDate.of(2024, 4, 1))
                );
                
                repository.saveAll(documents);
                System.out.println("Initialized database with " + documents.size() + " sample documents");
            }
        };
    }
} 