package cl.ifga.demo_fhir.dto.encounter;

import java.time.OffsetDateTime;

public record EncounterResponse(
        Long id,
        Long appointmentId,
        OffsetDateTime startAt,
        OffsetDateTime endAt,
        String status
) {}
