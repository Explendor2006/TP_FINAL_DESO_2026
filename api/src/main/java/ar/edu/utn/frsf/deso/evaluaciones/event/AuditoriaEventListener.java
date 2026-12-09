package ar.edu.utn.frsf.deso.evaluaciones.event;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IAuditoriaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.Auditoria;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Observador que escucha eventos {@link EntidadAuditadaEvent} y persiste el registro de auditoría.
 */
@Component
public class AuditoriaEventListener {

    private final IAuditoriaDAO auditoriaDAO;

    public AuditoriaEventListener(IAuditoriaDAO auditoriaDAO) {
        this.auditoriaDAO = auditoriaDAO;
    }

    @EventListener
    public void onEntidadAuditada(EntidadAuditadaEvent event) {
        Auditoria auditoria = new Auditoria(
                event.idUsuario(),
                LocalDateTime.now(),
                event.accion(),
                event.entidad(),
                event.detalle()
        );
        auditoriaDAO.insertar(auditoria);
    }
}
