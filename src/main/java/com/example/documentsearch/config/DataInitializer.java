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
                String textContent = """
                A random paragraph can also be an excellent way for a writer to tackle writers' 
                block. Writing block can often happen due to being stuck with a current project that the writer is 
                trying to complete. By inserting a completely random paragraph from which to begin, it can take down some of the issues that may have been causing the writers' block in the first place.
                """;
                List<Document> documents = Arrays.asList(
                    // Type A Documents
                    new Document(null, "A", "Affirmative", 2.5, 
                        textContent, LocalDate.of(2024, 1, 15)),
                    new Document(null, "A", "Part B", 1.8, 
                        textContent, LocalDate.of(2024, 1, 20)),
                    new Document(null, "A", "Supplement B", 3.2, 
                        textContent, LocalDate.of(2024, 2, 1)),
                        
                    // Type B Documents
                    new Document(null, "B", "Affirmative", 4.1, 
                        textContent, LocalDate.of(2024, 2, 10)),
                    new Document(null, "B", "Part B", 2.9, 
                        textContent, LocalDate.of(2024, 2, 15)),
                    new Document(null, "B", "Supplement B", 1.5, 
                        textContent, LocalDate.of(2024, 2, 25)),
                        
                    // Type C Documents
                    new Document(null, "C", "Affirmative", 3.7, 
                        textContent, LocalDate.of(2024, 3, 1)),
                    new Document(null, "C", "Part B", 2.3, 
                        textContent, LocalDate.of(2024, 3, 10)),
                    new Document(null, "C", "Supplement B", 4.5, 
                        textContent, LocalDate.of(2024, 3, 15)),
                        
                    // Additional mixed documents
                    new Document(null, "A", "Affirmative", 1.9, 
                        textContent, LocalDate.of(2024, 3, 20)),
                    new Document(null, "B", "Part B", 3.8, 
                        textContent, LocalDate.of(2024, 3, 25)),
                    new Document(null, "C", "Supplement B", 2.1, 
                        textContent, LocalDate.of(2024, 4, 1))
                );
                
                repository.saveAll(documents);
                System.out.println("Initialized database with " + documents.size() + " sample documents");
            }
        };
    }
} 