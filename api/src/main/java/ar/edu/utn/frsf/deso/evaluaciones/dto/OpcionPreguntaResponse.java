package ar.edu.utn.frsf.deso.evaluaciones.dto;

/**
 * Respuesta con los datos de una opción de respuesta de una pregunta.
 */
public record OpcionPreguntaResponse(
        Long id,
        Integer orden,
        String texto,
        Double puntaje
) {
}
