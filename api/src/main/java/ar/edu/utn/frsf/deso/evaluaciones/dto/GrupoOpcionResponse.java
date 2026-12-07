package ar.edu.utn.frsf.deso.evaluaciones.dto;

import java.util.List;

/**
 * Respuesta con los datos de un grupo de opciones de respuesta y sus ítems ordenados.
 */
public record GrupoOpcionResponse(
        Long id,
        String nombre,
        String descripcion,
        Boolean activo,
        List<ItemOpcionResponse> items
) {
}
