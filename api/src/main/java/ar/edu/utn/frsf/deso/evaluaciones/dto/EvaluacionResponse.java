package ar.edu.utn.frsf.deso.evaluaciones.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Respuesta tras iniciar o consultar una evaluación con los cuestionarios y claves generadas (CU 25).
 */
public record EvaluacionResponse(
        Long idEvaluacion,
        String nroEvaluacion,
        Long idPerfil,
        String codigoPerfil,
        String nombrePerfil,
        String nombreEmpresa,
        LocalDateTime fechaCreacion,
        String nombreArchivoSugerido,
        List<CandidatoClaveDTO> candidatos
) {
}
