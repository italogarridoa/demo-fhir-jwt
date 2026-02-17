package cl.ifga.demo_fhir.dto.patient;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PatientRequest(
        @NotBlank(message = "identifier es obligatorio")
        @Size(max = 80, message = "identifier máximo 80 caracteres")
        String identifier,

        @NotBlank(message = "givenName es obligatorio")
        @Size(max = 80, message = "givenName máximo 80 caracteres")
        String givenName,

        @NotBlank(message = "familyName es obligatorio")
        @Size(max = 80, message = "familyName máximo 80 caracteres")
        String familyName,

        LocalDate birthDate,

        @Pattern(
                regexp = "male|female|other|unknown",
                message = "gender debe ser: male, female, other, unknown"
        )
        String gender
) {}
