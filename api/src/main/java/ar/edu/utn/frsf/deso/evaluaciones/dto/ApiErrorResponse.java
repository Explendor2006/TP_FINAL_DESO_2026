package ar.edu.utn.frsf.deso.evaluaciones.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO estándar para respuestas de error de la API REST.
 */
public record ApiErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        List<String> details
) {
    public ApiErrorResponse(int status, String error, String message, List<String> details) {
        this(LocalDateTime.now(), status, error, message, details);
    }
}
