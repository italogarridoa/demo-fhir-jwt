package cl.ifga.demo_fhir.mapper;

import cl.ifga.demo_fhir.dto.patient.PatientRequest;
import cl.ifga.demo_fhir.dto.patient.PatientResponse;
import cl.ifga.demo_fhir.dto.practitioner.PractitionerRequest;
import cl.ifga.demo_fhir.dto.practitioner.PractitionerResponse;
import cl.ifga.demo_fhir.entity.PatientEntity;
import cl.ifga.demo_fhir.entity.PractitionerEntity;
import cl.ifga.demo_fhir.dto.appointment.AppointmentResponse;
import cl.ifga.demo_fhir.entity.AppointmentEntity;
import cl.ifga.demo_fhir.dto.encounter.EncounterResponse;
import cl.ifga.demo_fhir.entity.EncounterEntity;
import org.springframework.stereotype.Component;

@Component
public class ApiMapper {

    public PatientResponse toResponse(PatientEntity e) {
        return new PatientResponse(
                e.getId(),
                e.getIdentifier(),
                e.getGivenName(),
                e.getFamilyName(),
                e.getBirthDate(),
                e.getGender()
        );
    }

    public void apply(PatientEntity e, PatientRequest r) {
        e.setIdentifier(r.identifier());
        e.setGivenName(r.givenName());
        e.setFamilyName(r.familyName());
        e.setBirthDate(r.birthDate());
        e.setGender(r.gender());
    }

    public PractitionerResponse toResponse(PractitionerEntity e) {
        return new PractitionerResponse(
                e.getId(),
                e.getIdentifier(),
                e.getName(),
                e.getSpecialty()
        );
    }

    public void apply(PractitionerEntity e, PractitionerRequest r) {
        e.setIdentifier(r.identifier());
        e.setName(r.name());
        e.setSpecialty(r.specialty());
    }

    public AppointmentResponse toResponse(AppointmentEntity e) {
        return new AppointmentResponse(
                e.getId(),
                e.getPatient().getId(),
                e.getPractitioner().getId(),
                e.getStartAt(),
                e.getEndAt()
        );
    }

    public EncounterResponse toResponse(EncounterEntity e) {
        return new EncounterResponse(
                e.getId(),
                e.getAppointment().getId(),
                e.getStartAt(),
                e.getEndAt(),
                e.getStatus()
        );
    }
}
