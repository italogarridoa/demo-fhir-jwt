package cl.ifga.demo_fhir.repository;

import cl.ifga.demo_fhir.entity.EncounterEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EncounterRepository extends JpaRepository<EncounterEntity, Long> {
    Optional<EncounterEntity> findByAppointment_Id(Long appointmentId);
}
