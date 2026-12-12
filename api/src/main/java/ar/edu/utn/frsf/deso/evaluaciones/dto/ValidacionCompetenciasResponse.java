package ar.edu.utn.frsf.deso.evaluaciones.dto;

import java.util.List;

/**
 * Resultado de verificar si todas las competencias requeridas de un puesto son evaluables (CU 25).
 */
public record ValidacionCompetenciasResponse(
        Long idPerfil,
        String codigoPerfil,
        String nombrePerfil,
        String nombreEmpresa,
        boolean evaluable,
        String mensaje,
        List<CompetenciaRequeridaResponse> competenciasRequeridas,
        List<String> competenciasNoEvaluables
) {
}
