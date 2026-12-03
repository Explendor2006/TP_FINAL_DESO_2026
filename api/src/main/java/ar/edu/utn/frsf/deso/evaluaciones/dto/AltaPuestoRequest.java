package ar.edu.utn.frsf.deso.evaluaciones.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Solicitud de creación de un puesto o función (CU 09).
 */
public record AltaPuestoRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 50, message = "El código no puede superar los 50 caracteres")
        String codigo,

        @NotBlank(message = "El nombre del puesto es obligatorio")
        @Size(max = 150, message = "El nombre del puesto no puede superar los 150 caracteres")
        String nombre,

        @NotBlank(message = "La descripción es obligatoria")
        String descripcion,

        @NotNull(message = "La empresa es obligatoria")
        Long idEmpresa,

        @NotEmpty(message = "Debe asignar al menos una competencia requerida")
        @Valid
        List<CompetenciaRequeridaRequest> competencias
) {
}
