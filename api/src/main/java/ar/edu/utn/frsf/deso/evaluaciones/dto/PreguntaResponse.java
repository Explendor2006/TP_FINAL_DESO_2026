package ar.edu.utn.frsf.deso.evaluaciones.dto;

import ar.edu.utn.frsf.deso.evaluaciones.model.TipoPregunta;

import java.util.List;

/**
 * Respuesta completa de una pregunta para el banco de preguntas (CU 20-23).
 */
public record PreguntaResponse(
        Long id,
        Long idFactor,
        String factorNombre,
        Long idCompetencia,
        String competenciaNombre,
        Long idGrupoOpcion,
        String grupoOpcionNombre,
        String nombre,
        String enunciado,
        String descripcion,
        TipoPregunta tipo,
        Boolean activa,
        List<OpcionPreguntaResponse> opciones
) {
}
