package ar.edu.utn.frsf.deso.evaluaciones.dto;

import java.time.LocalDateTime;

/**
 * Fila de candidato dentro del reporte de Orden de Mérito (CU 28).
 * El puntaje se informa únicamente para cuestionarios en estado {@code COMPLETO}.
 */
public record CandidatoOrdenMeritoDTO(
        Integer posicion,
        Long idCandidato,
        Long idCuestionario,
        String nroEvaluacion,
        String tipoDocumento,
        String nroDocumento,
        String apellido,
        String nombre,
        String estado,
        Double puntajeObtenido,
        Double porcentajeLogroPromedio,
        boolean alcanzaMinimos,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        LocalDateTime fechaUltimoIngreso,
        Integer cantidadAccesos
) {
    /**
     * Crea una copia de este registro asignándole una posición en el orden de mérito.
     */
    public CandidatoOrdenMeritoDTO conPosicion(Integer nuevaPosicion) {
        return new CandidatoOrdenMeritoDTO(
                nuevaPosicion, idCandidato, idCuestionario, nroEvaluacion,
                tipoDocumento, nroDocumento, apellido, nombre, estado,
                puntajeObtenido, porcentajeLogroPromedio, alcanzaMinimos,
                fechaInicio, fechaFin, fechaUltimoIngreso, cantidadAccesos
        );
    }
}
