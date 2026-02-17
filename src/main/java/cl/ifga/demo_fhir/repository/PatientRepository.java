package cl.ifga.demo_fhir.repository;

import cl.ifga.demo_fhir.entity.PatientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<PatientEntity, Long> {
    Optional<PatientEntity> findByIdentifier(String identifier);
}
