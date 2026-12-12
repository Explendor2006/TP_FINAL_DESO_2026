package ar.edu.utn.frsf.deso.evaluaciones.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Respuesta integral del estado actual de un cuestionario y el bloque a responder en el wizard (CU 26).
 */
public record CuestionarioEstadoResponse(
        Long idCuestionario,
        String estado,
        boolean puedeContinuar,
        String mensaje,
        String instrucciones,
        String nombrePuesto,
        String nombreEmpresa,
        Integer tiempoMaximoMinutos,
        Long tiempoRestanteSegundos,
        Integer cantidadAccesos,
        Integer cantidadMaximaAccesos,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        Integer numeroBloqueActual,
        Integer totalBloques,
        Double porcentajeAvance,
        boolean esUltimoBloque,
        BloqueDTO bloqueActual
) {
    /**
     * Representación de un bloque del wizard con sus preguntas y opciones.
     */
    public record BloqueDTO(
            Long idBloque,
            Integer numero,
            List<PreguntaBloqueDTO> preguntas
    ) {
    }

    /**
     * Pregunta presentada al candidato dentro de un bloque (sin exponer puntajes).
     */
    public record PreguntaBloqueDTO(
            Long idPregunta,
            Integer orden,
            String nombre,
            String enunciado,
            String descripcion,
            List<OpcionBloqueDTO> opciones
    ) {
    }

    /**
     * Opción seleccionable dentro de una pregunta (oculta el puntaje al candidato).
     */
    public record OpcionBloqueDTO(
            Long idOpcion,
            Integer orden,
            String texto
    ) {
    }
}
