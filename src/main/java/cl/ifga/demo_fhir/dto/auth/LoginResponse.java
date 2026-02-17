package cl.ifga.demo_fhir.dto.auth;

public record LoginResponse(
        String tokenType,
        String accessToken
) {}
