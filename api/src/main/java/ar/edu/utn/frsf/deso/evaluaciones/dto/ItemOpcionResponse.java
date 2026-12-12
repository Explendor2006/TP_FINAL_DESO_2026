package ar.edu.utn.frsf.deso.evaluaciones.dto;

/**
 * Respuesta con los datos de un ítem perteneciente a un grupo de opciones.
 */
public record ItemOpcionResponse(
        Long id,
        Integer orden,
        String descripcion
) {
}
