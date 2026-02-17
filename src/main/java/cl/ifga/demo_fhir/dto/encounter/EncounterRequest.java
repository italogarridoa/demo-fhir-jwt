package cl.ifga.demo_fhir.dto.encounter;

import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record EncounterRequest(

        @NotNull(message = "appointmentId es obligatorio")
        Long appointmentId,

        @NotNull(message = "startAt es obligatorio")
        OffsetDateTime startAt,

        @NotNull(message = "endAt es obligatorio")
        OffsetDateTime endAt,

        @NotNull(message = "status es obligatorio")
        String status
) {}
