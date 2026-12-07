package ar.edu.utn.frsf.deso.evaluaciones.event;

/**
 * Evento de dominio publicado cuando una operación crítica debe registrarse en auditoría (patrón Observer).
 */
public record EntidadAuditadaEvent(
        Long idUsuario,
        String accion,
        String entidad,
        String detalle
) {
}
