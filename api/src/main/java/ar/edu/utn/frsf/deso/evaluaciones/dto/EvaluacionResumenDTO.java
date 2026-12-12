package ar.edu.utn.frsf.deso.evaluaciones.dto;

import java.time.LocalDateTime;

/**
 * Resumen de una evaluación asociada a un puesto para la selección previa al Orden de Mérito (CU 28).
 */
public record EvaluacionResumenDTO(
        Long idEvaluacion,
        String nroEvaluacion,
        LocalDateTime fechaCreacion,
        int cantidadCandidatos,
        int evaluacionesCompletas
) {
}
