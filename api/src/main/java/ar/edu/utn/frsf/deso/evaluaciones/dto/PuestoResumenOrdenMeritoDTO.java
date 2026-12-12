package ar.edu.utn.frsf.deso.evaluaciones.dto;

/**
 * Resumen de un puesto con estadísticas de evaluaciones y cuestionarios para CU 28.
 */
public record PuestoResumenOrdenMeritoDTO(
        Long idPerfil,
        String codigo,
        String nombre,
        String nombreEmpresa,
        int cantidadEvaluaciones,
        int cantidadCandidatos,
        int evaluacionesCompletas
) {
}
