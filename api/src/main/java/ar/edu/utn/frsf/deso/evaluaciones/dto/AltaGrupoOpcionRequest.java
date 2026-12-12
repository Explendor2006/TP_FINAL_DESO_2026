package ar.edu.utn.frsf.deso.evaluaciones.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Solicitud de alta de un grupo de opciones de respuesta (CU 29).
 */
public record AltaGrupoOpcionRequest(
        @NotBlank(message = "El nombre del grupo de opciones es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        @NotBlank(message = "La descripción del grupo de opciones es obligatoria")
        String descripcion,

        @NotEmpty(message = "Debe incluir al menos un ítem de opción de respuesta")
        @Valid
        List<ItemOpcionRequest> items
) {
}
