package cl.ifga.demo_fhir.service;

import cl.ifga.demo_fhir.entity.*;
import cl.ifga.demo_fhir.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
public class FlowService {

    private final PatientRepository patientRepository;
    private final PractitionerRepository practitionerRepository;
    private final AppointmentRepository appointmentRepository;
    private final EncounterRepository encounterRepository;

    public FlowService(PatientRepository patientRepository,
                       PractitionerRepository practitionerRepository,
                       AppointmentRepository appointmentRepository,
                       EncounterRepository encounterRepository) {
        this.patientRepository = patientRepository;
        this.practitionerRepository = practitionerRepository;
        this.appointmentRepository = appointmentRepository;
        this.encounterRepository = encounterRepository;
    }

    @Transactional
    public FlowResult createBasicFlow(FlowRequest req) {

        // 1) paciente (si existe por identifier lo reutilizo)
        PatientEntity patient = patientRepository.findByIdentifier(req.patientIdentifier())
                .orElseGet(() -> {
                    PatientEntity p = new PatientEntity();
                    p.setIdentifier(req.patientIdentifier());
                    p.setGivenName(req.patientGivenName());
                    p.setFamilyName(req.patientFamilyName());
                    p.setBirthDate(req.patientBirthDate());
                    p.setGender(req.patientGender());
                    return patientRepository.save(p);
                });

        // 2) medico (si existe por identifier lo reutilizo)
        PractitionerEntity practitioner = practitionerRepository.findByIdentifier(req.practitionerIdentifier())
                .orElseGet(() -> {
                    PractitionerEntity pr = new PractitionerEntity();
                    pr.setIdentifier(req.practitionerIdentifier());
                    pr.setName(req.practitionerName());
                    pr.setSpecialty(req.practitionerSpecialty());
                    return practitionerRepository.save(pr);
                });

        // 3) cita
        AppointmentEntity appt = new AppointmentEntity();
        appt.setPatient(patient);
        appt.setPractitioner(practitioner);
        appt.setStartAt(req.appointmentStartAt());
        appt.setEndAt(req.appointmentEndAt());
        appt.setStatus("booked");
        appt = appointmentRepository.save(appt);

        // 4) encuentro
        EncounterEntity enc = new EncounterEntity();
        enc.setAppointment(appt);
        enc.setStartAt(req.appointmentStartAt());
        enc.setEndAt(req.appointmentEndAt());
        enc.setStatus("in-progress");
        enc = encounterRepository.save(enc);

        return new FlowResult(
                patient.getId(),
                practitioner.getId(),
                appt.getId(),
                enc.getId()
        );
    }

    // DTOs internos del service (pueden ir en archivos separados si quieres)
    public record FlowRequest(
            String patientIdentifier,
            String patientGivenName,
            String patientFamilyName,
            java.time.LocalDate patientBirthDate,
            String patientGender,

            String practitionerIdentifier,
            String practitionerName,
            String practitionerSpecialty,

            OffsetDateTime appointmentStartAt,
            OffsetDateTime appointmentEndAt
    ) {}

    public record FlowResult(
            Long patientId,
            Long practitionerId,
            Long appointmentId,
            Long encounterId
    ) {}
}
