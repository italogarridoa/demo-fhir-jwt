package cl.ifga.demo_fhir.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest req) {

        // 1) Intenta detectar ConstraintViolation de Hibernate (PostgreSQL unique, FK, etc.)
        Throwable root = ex.getMostSpecificCause();
        String message = "Violación de integridad de datos";

        // 2) Si es unique constraint, devolvemos 409
        HttpStatus status = HttpStatus.CONFLICT;

        // A veces el root es org.hibernate.exception.ConstraintViolationException
        if (ex.getCause() instanceof ConstraintViolationException cve) {
            String constraintName = cve.getConstraintName();
            if (constraintName != null) {
                message = "Violación de constraint: " + constraintName;
            }
        }

        // 3) Mejoramos el mensaje para casos típicos (PostgreSQL)
        String rootMsg = root != null ? root.getMessage() : null;
        if (rootMsg != null) {
            // Ejemplo Postgres: "duplicate key value violates unique constraint \"uk_xxx\""
            if (rootMsg.toLowerCase().contains("duplicate key value violates unique constraint")
                    || rootMsg.toLowerCase().contains("violates unique constraint")) {
                status = HttpStatus.CONFLICT;
                message = "Recurso duplicado (unique constraint)";
            }

            // FK típica: "violates foreign key constraint"
            if (rootMsg.toLowerCase().contains("violates foreign key constraint")) {
                status = HttpStatus.BAD_REQUEST;
                message = "Referencia inválida (foreign key constraint)";
            }

            // Si quieres mostrar el nombre exacto del constraint (opcional)
            String constraint = extractQuotedConstraint(rootMsg);
            if (constraint != null) {
                message = message + ": " + constraint;
            }
        }

        ApiError body = new ApiError(
                OffsetDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                req.getRequestURI(),
                null
        );

        return ResponseEntity.status(status).body(body);
    }

    private String extractQuotedConstraint(String text) {
        // Extrae el texto entre comillas dobles: "uk_xxx"
        Pattern p = Pattern.compile("\"([^\"]+)\"");
        Matcher m = p.matcher(text);
        return m.find() ? m.group(1) : null;
    }



    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(fe ->
                fieldErrors.put(fe.getField(), fe.getDefaultMessage())
        );

        ApiError body = new ApiError(
                OffsetDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                "Validación fallida",
                req.getRequestURI(),
                fieldErrors
        );
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatus(ResponseStatusException ex, HttpServletRequest req) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());

        ApiError body = new ApiError(
                OffsetDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                ex.getReason(),
                req.getRequestURI(),
                null
        );
        return ResponseEntity.status(status).body(body);
    }

    // Para otros errores de Spring que heredan de ErrorResponseException
    @ExceptionHandler(ErrorResponseException.class)
    public ResponseEntity<ApiError> handleErrorResponse(ErrorResponseException ex, HttpServletRequest req) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        ApiError body = new ApiError(
                OffsetDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                req.getRequestURI(),
                null
        );
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest req) {
        ApiError body = new ApiError(
                OffsetDateTime.now(),
                500,
                "Internal Server Error",
                "Ocurrió un error inesperado",
                req.getRequestURI(),
                null
        );
        return ResponseEntity.status(500).body(body);
    }
}
