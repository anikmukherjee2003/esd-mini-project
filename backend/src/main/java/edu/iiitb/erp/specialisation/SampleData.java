package edu.iiitb.erp.specialisation;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@Configuration
public class SampleData {
    @Bean
    CommandLineRunner seed(SpecialisationRepository specialisations, CourseRepository courses, JdbcTemplate jdbc) {
        return args -> {
            migrateLegacyCourseLinks(jdbc);
            if (specialisations.count() != 0) return;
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
        jdbc.update("INSERT INTO specialisation_course (course_id, specialisation_id) SELECT id, specialisation_id FROM courses WHERE specialisation_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM specialisation_course sc WHERE sc.course_id = courses.id AND sc.specialisation_id = courses.specialisation_id)");
    }
}
