package ar.edu.utn.frsf.deso.evaluaciones.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Solicitud para confirmar e iniciar una evaluación generando cuestionarios y claves (CU 25).
 */
public record CrearEvaluacionRequest(
        @NotNull(message = "Debe seleccionar una función o puesto")
        Long idPerfil,

        @NotNull(message = "Debe indicar el consultor responsable")
        Long idConsultor,

        @NotEmpty(message = "Debe seleccionar uno o más candidatos")
        List<Long> idsCandidatos
) {
}
