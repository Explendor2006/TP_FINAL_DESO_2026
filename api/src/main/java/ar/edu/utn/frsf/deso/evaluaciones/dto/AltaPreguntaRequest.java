package ar.edu.utn.frsf.deso.evaluaciones.dto;

import ar.edu.utn.frsf.deso.evaluaciones.model.TipoPregunta;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Solicitud de alta de pregunta (CU 21).
 */
public record AltaPreguntaRequest(
        @NotNull(message = "El factor es obligatorio")
        Long idFactor,

        @NotNull(message = "El grupo de opciones de respuesta es obligatorio")
        Long idGrupoOpcion,

        @NotBlank(message = "El nombre de la pregunta es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        @NotBlank(message = "El enunciado de la pregunta es obligatorio")
        String enunciado,

        String descripcion,

        TipoPregunta tipo,

        @NotEmpty(message = "Debe especificar las ponderaciones de las opciones de respuesta")
        @Valid
        List<PonderacionOpcionRequest> ponderaciones
) {
}
