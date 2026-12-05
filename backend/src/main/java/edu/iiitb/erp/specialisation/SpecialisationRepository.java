package edu.iiitb.erp.specialisation;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SpecialisationRepository extends JpaRepository<Specialisation, Long> {
    Optional<Specialisation> findByNameIgnoreCase(String name);
}
