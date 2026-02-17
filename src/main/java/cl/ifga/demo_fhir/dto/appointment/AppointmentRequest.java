package cl.ifga.demo_fhir.dto.appointment;

import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record AppointmentRequest(

        @NotNull(message = "patientId es obligatorio")
        Long patientId,

        @NotNull(message = "practitionerId es obligatorio")
        Long practitionerId,

        @NotNull(message = "startAt es obligatorio")
        OffsetDateTime startAt,

        @NotNull(message = "endAt es obligatorio")
        OffsetDateTime endAt
) {}
