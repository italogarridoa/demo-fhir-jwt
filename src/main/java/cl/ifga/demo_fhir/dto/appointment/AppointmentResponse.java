package cl.ifga.demo_fhir.dto.appointment;

import java.time.OffsetDateTime;

public record AppointmentResponse(
        Long id,
        Long patientId,
        Long practitionerId,
        OffsetDateTime startAt,
        OffsetDateTime endAt
) {}
