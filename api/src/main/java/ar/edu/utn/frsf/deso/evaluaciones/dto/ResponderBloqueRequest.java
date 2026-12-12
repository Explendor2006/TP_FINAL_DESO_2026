package ar.edu.utn.frsf.deso.evaluaciones.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Solicitud con las respuestas elegidas por el candidato para el bloque actual (CU 26).
 */
public record ResponderBloqueRequest(
        @NotEmpty(message = "Debe responder todas las preguntas del bloque")
        @Valid
        List<RespuestaItemRequest> respuestas
) {
    /**
     * Respuesta individual para una pregunta del bloque.
     */
    public record RespuestaItemRequest(
            @NotNull(message = "Falta el identificador de la pregunta")
            Long idPregunta,

            @NotNull(message = "Debe seleccionar una opción de respuesta")
            Long idOpcion
    ) {
    }
}
