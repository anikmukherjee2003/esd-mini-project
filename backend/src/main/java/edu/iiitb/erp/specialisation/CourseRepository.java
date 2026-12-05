package edu.iiitb.erp.specialisation;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findBySpecialisationIdOrderByCodeAsc(Long specialisationId);
    boolean existsBySpecialisationId(Long specialisationId);
}
