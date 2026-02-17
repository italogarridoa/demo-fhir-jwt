package cl.ifga.demo_fhir.repository;

import cl.ifga.demo_fhir.entity.AppointmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<AppointmentEntity, Long> {}
