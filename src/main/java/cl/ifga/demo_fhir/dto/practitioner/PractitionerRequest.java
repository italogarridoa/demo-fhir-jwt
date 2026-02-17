package cl.ifga.demo_fhir.dto.practitioner;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PractitionerRequest(
        @NotBlank(message = "identifier es obligatorio")
        @Size(max = 80, message = "identifier máximo 80 caracteres")
        String identifier,

        @NotBlank(message = "name es obligatorio")
        @Size(max = 120, message = "name máximo 120 caracteres")
        String name,

        @Size(max = 120, message = "specialty máximo 120 caracteres")
        String specialty
) {}
