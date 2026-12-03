package ar.edu.utn.frsf.deso.evaluaciones.dto;

import ar.edu.utn.frsf.deso.evaluaciones.model.TipoCompetencia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Solicitud de creación de una competencia (CU 13).
 */
public record AltaCompetenciaRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 50, message = "El código no puede superar los 50 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        @NotBlank(message = "La descripción es obligatoria")
        String descripcion,

        @NotNull(message = "El tipo de competencia es obligatorio")
        TipoCompetencia tipo
) {
}
