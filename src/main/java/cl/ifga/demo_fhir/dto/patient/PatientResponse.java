package cl.ifga.demo_fhir.dto.patient;

import java.time.LocalDate;

public record PatientResponse(
        Long id,
        String identifier,
        String givenName,
        String familyName,
        LocalDate birthDate,
        String gender
) {}
