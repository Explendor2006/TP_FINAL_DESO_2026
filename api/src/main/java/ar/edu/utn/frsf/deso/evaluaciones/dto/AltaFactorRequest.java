package ar.edu.utn.frsf.deso.evaluaciones.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Solicitud de creación de un factor dentro de una competencia (CU 17).
 */
public record AltaFactorRequest(
        @NotNull(message = "La competencia es obligatoria")
        Long idCompetencia,

        @NotBlank(message = "El código es obligatorio")
        @Size(max = 50, message = "El código no puede superar los 50 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        @NotBlank(message = "La descripción es obligatoria")
        String descripcion,

        @NotNull(message = "El número de orden es obligatorio")
        @Min(value = 1, message = "El número de orden debe ser mayor o igual a 1")
        Integer orden
) {
}
