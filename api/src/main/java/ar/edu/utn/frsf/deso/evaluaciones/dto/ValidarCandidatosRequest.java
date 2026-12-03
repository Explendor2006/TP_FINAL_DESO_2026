package ar.edu.utn.frsf.deso.evaluaciones.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Solicitud para validar si un conjunto de candidatos posee cuestionarios activos o en proceso.
 */
public record ValidarCandidatosRequest(
        @NotEmpty(message = "Debe seleccionar uno o más candidatos")
        List<Long> idsCandidatos
) {
}
