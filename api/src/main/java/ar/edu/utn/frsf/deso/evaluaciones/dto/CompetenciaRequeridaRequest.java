package ar.edu.utn.frsf.deso.evaluaciones.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * Competencia y ponderación mínima requerida para un puesto (CU 09).
 */
public record CompetenciaRequeridaRequest(
        @NotNull(message = "La competencia es obligatoria")
        Long idCompetencia,

        @NotNull(message = "La ponderación mínima es obligatoria")
        @DecimalMin(value = "0.0", message = "La ponderación mínima debe ser >= 0")
        @DecimalMax(value = "10.0", message = "La ponderación mínima debe ser <= 10")
        Double puntajeMinimo
) {
}
