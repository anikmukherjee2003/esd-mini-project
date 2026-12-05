package edu.iiitb.erp.specialisation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    @Query("select c from Course c join c.specialisations s where s.id = :specialisationId order by c.code")
    List<Course> findBySpecialisationIdOrderByCodeAsc(@Param("specialisationId") Long specialisationId);
    @Query("select (count(c) > 0) from Course c join c.specialisations s where s.id = :specialisationId")
    boolean existsBySpecialisationId(@Param("specialisationId") Long specialisationId);
}
