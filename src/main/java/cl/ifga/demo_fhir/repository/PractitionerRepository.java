package cl.ifga.demo_fhir.repository;

import cl.ifga.demo_fhir.entity.PractitionerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PractitionerRepository extends JpaRepository<PractitionerEntity, Long> {
    Optional<PractitionerEntity> findByIdentifier(String identifier);
}
