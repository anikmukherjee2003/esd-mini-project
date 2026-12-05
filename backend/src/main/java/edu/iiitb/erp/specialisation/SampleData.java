package edu.iiitb.erp.specialisation;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SampleData {
    @Bean
    @org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
    CommandLineRunner seed(SpecialisationRepository specialisations, CourseRepository courses) {
        return args -> {
            if (specialisations.count() != 0 || courses.count() != 0) return;
            var theory = specialisations.save(new Specialisation("Theory & Systems", "Foundations of computing, systems, and algorithms."));
            var data = specialisations.save(new Specialisation("Data Science", "Methods and tools for extracting insight from data."));
            courses.save(new Course("CS201", "Design and Analysis of Algorithms", theory));
            courses.save(new Course("CS301", "Operating Systems", theory));
            courses.save(new Course("DS201", "Introduction to Data Science", data));
        };
    }
}
