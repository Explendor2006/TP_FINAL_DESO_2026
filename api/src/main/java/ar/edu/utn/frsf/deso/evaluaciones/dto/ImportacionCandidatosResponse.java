package ar.edu.utn.frsf.deso.evaluaciones.dto;

/**
 * Estadísticas resultantes de la importación CSV de candidatos (CU 06).
 */
public record ImportacionCandidatosResponse(
        int creados,
        int actualizados,
        int eliminados,
        int totalProcesados
) {
}
