package ar.edu.utn.frsf.deso.evaluaciones.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Ponderación asignada a un ítem del grupo de opciones de respuesta al crear/modificar una pregunta.
 */
public record PonderacionOpcionRequest(
        @NotNull(message = "El orden de la opción es obligatorio")
        @Min(value = 1, message = "El orden debe ser mayor o igual a 1")
        Integer orden,

        @NotNull(message = "La ponderación es obligatoria")
        @DecimalMin(value = "0.0", message = "La ponderación no puede ser negativa")
        @DecimalMax(value = "10.0", message = "La ponderación no puede superar 10")
        Double puntaje
) {
}
