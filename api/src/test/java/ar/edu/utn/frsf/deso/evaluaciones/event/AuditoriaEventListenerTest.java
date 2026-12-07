package ar.edu.utn.frsf.deso.evaluaciones.event;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IAuditoriaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.Auditoria;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuditoriaEventListenerTest {

    @Mock
    private IAuditoriaDAO auditoriaDAO;

    @InjectMocks
    private AuditoriaEventListener listener;

    @Test
    void onEntidadAuditada_persisteAuditoriaEnDao() {
        EntidadAuditadaEvent event = new EntidadAuditadaEvent(2L, "BAJA", "PREGUNTA", "Detalle prueba");

        listener.onEntidadAuditada(event);

        ArgumentCaptor<Auditoria> captor = ArgumentCaptor.forClass(Auditoria.class);
        verify(auditoriaDAO).insertar(captor.capture());
        Auditoria guardada = captor.getValue();
        assertEquals(2L, guardada.getIdUsuario());
        assertEquals("BAJA", guardada.getAccion());
        assertEquals("PREGUNTA", guardada.getEntidad());
        assertEquals("Detalle prueba", guardada.getDetalle());
        assertNotNull(guardada.getFechaHora());
    }
}
