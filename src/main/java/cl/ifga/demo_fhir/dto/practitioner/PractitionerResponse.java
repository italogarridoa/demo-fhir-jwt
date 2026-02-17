package cl.ifga.demo_fhir.dto.practitioner;

public record PractitionerResponse(
        Long id,
        String identifier,
        String name,
        String specialty
) {}
