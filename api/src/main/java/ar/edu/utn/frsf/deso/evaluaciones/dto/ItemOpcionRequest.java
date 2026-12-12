package ar.edu.utn.frsf.deso.evaluaciones.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Ítem de opción de respuesta dentro de un grupo plantilla (CU 29).
 */
public record ItemOpcionRequest(
        @NotNull(message = "El orden de visualización es obligatorio")
        @Min(value = 1, message = "El orden de visualización debe ser mayor o igual a 1")
        Integer orden,

        @NotBlank(message = "La descripción del ítem es obligatoria")
        @Size(max = 255, message = "La descripción del ítem no puede superar los 255 caracteres")
        String descripcion
) {
}
