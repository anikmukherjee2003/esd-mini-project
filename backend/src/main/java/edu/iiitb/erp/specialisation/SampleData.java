package edu.iiitb.erp.specialisation;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class SampleData {
    @Bean
    @ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
    CommandLineRunner seed(SpecialisationRepository specialisations, CourseRepository courses, JdbcTemplate jdbc) {
        return args -> {
            migrateLegacyCourseLinks(jdbc);
            if (specialisations.count() != 0 || courses.count() != 0) return;

            var theory = specialisations.save(new Specialisation("Theory & Systems", "Foundations of computing, systems, and algorithms."));
            var data = specialisations.save(new Specialisation("Data Science", "Methods and tools for extracting insight from data."));
            courses.save(new Course("CS201", "Design and Analysis of Algorithms", theory));
            courses.save(new Course("CS301", "Operating Systems", theory));
            courses.save(new Course("DS201", "Introduction to Data Science", data));
        };
    }

    private void migrateLegacyCourseLinks(JdbcTemplate jdbc) {
        boolean legacyColumn = jdbc.execute((org.springframework.jdbc.core.ConnectionCallback<Boolean>) connection -> {
            try (var columns = connection.getMetaData().getColumns(null, null, "COURSES", "SPECIALISATION_ID")) {
                return columns.next();
            }
        });
        if (!legacyColumn) return;
        jdbc.update("""
            INSERT INTO specialisation_course (course_id, specialisation_id)
            SELECT c.id, c.specialisation_id
            FROM courses c
            WHERE c.specialisation_id IS NOT NULL
              AND NOT EXISTS (
                  SELECT 1 FROM specialisation_course sc
                  WHERE sc.course_id = c.id AND sc.specialisation_id = c.specialisation_id
              )
            """);
    }
}
