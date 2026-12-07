package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IGrupoOpcionRespuestaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaGrupoOpcionRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.GrupoOpcionResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ItemOpcionRequest;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.exception.ResourceNotFoundException;
import ar.edu.utn.frsf.deso.evaluaciones.model.GrupoOpcionRespuesta;
import ar.edu.utn.frsf.deso.evaluaciones.model.ItemOpcionRespuesta;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorOpcionesRespuestaTest {

    @Mock
    private IGrupoOpcionRespuestaDAO grupoOpcionDAO;

    @InjectMocks
    private GestorOpcionesRespuesta gestorOpcionesRespuesta;

    @Test
    void altaGrupoOpcion_conDatosValidos_normalizaEInserta() {
        AltaGrupoOpcionRequest req = new AltaGrupoOpcionRequest(
                " escala 3 ",
                " escala basica de 3 niveles ",
                List.of(
                        new ItemOpcionRequest(2, " medio "),
                        new ItemOpcionRequest(1, " bajo "),
                        new ItemOpcionRequest(3, " alto ")
                )
        );
        when(grupoOpcionDAO.existePorNombre("ESCALA 3")).thenReturn(false);
        doAnswer(inv -> {
            GrupoOpcionRespuesta g = inv.getArgument(0);
            g.setId(5L);
            return true;
        }).when(grupoOpcionDAO).insertar(any(GrupoOpcionRespuesta.class));

        GrupoOpcionResponse resp = gestorOpcionesRespuesta.altaGrupoOpcion(req);

        assertEquals(5L, resp.id());
        assertEquals("ESCALA 3", resp.nombre());
        assertEquals("ESCALA BASICA DE 3 NIVELES", resp.descripcion());
        assertTrue(resp.activo());
        assertEquals(3, resp.items().size());
        assertEquals("BAJO", resp.items().get(0).descripcion());
        assertEquals("MEDIO", resp.items().get(1).descripcion());
        assertEquals("ALTO", resp.items().get(2).descripcion());
        verify(grupoOpcionDAO).insertar(any(GrupoOpcionRespuesta.class));
    }

    @Test
    void altaGrupoOpcion_nombreDuplicado_lanzaBusinessException() {
        AltaGrupoOpcionRequest req = new AltaGrupoOpcionRequest(
                "ESCALA 3",
                "DESC",
                List.of(new ItemOpcionRequest(1, "UNO"))
        );
        when(grupoOpcionDAO.existePorNombre("ESCALA 3")).thenReturn(true);

        assertThrows(BusinessException.class, () -> gestorOpcionesRespuesta.altaGrupoOpcion(req));
    }

    @Test
    void altaGrupoOpcion_ordenNoConsecutivo_lanzaBusinessException() {
        AltaGrupoOpcionRequest req = new AltaGrupoOpcionRequest(
                "ESCALA ROTA",
                "DESC",
                List.of(
                        new ItemOpcionRequest(1, "UNO"),
                        new ItemOpcionRequest(3, "TRES")
                )
        );
        when(grupoOpcionDAO.existePorNombre("ESCALA ROTA")).thenReturn(false);

        assertThrows(BusinessException.class, () -> gestorOpcionesRespuesta.altaGrupoOpcion(req));
    }

    @Test
    void altaGrupoOpcion_descripcionItemRepetida_lanzaBusinessException() {
        AltaGrupoOpcionRequest req = new AltaGrupoOpcionRequest(
                "ESCALA REPETIDA",
                "DESC",
                List.of(
                        new ItemOpcionRequest(1, "IGUAL"),
                        new ItemOpcionRequest(2, " igual ")
                )
        );
        when(grupoOpcionDAO.existePorNombre("ESCALA REPETIDA")).thenReturn(false);

        assertThrows(BusinessException.class, () -> gestorOpcionesRespuesta.altaGrupoOpcion(req));
    }

    @Test
    void buscarPorNombreYObtenerPorId_delegaYValidaExistencia() {
        GrupoOpcionRespuesta grupo = new GrupoOpcionRespuesta();
        grupo.setId(1L);
        grupo.setNombre("VERDADERO / FALSO");
        grupo.setDescripcion("DICOTOMICA");
        grupo.setActivo(true);
        ItemOpcionRespuesta i1 = new ItemOpcionRespuesta();
        i1.setId(10L);
        i1.setOrden(1);
        i1.setDescripcion("VERDADERO");
        grupo.setItems(List.of(i1));

        when(grupoOpcionDAO.buscarPorNombre("VERDADERO")).thenReturn(List.of(grupo));
        when(grupoOpcionDAO.buscarPorId(1L)).thenReturn(Optional.of(grupo));
        when(grupoOpcionDAO.buscarPorId(99L)).thenReturn(Optional.empty());

        List<GrupoOpcionResponse> lista = gestorOpcionesRespuesta.buscarPorNombre("VERDADERO");
        assertEquals(1, lista.size());
        assertEquals("VERDADERO / FALSO", lista.get(0).nombre());

        GrupoOpcionResponse encontrado = gestorOpcionesRespuesta.obtenerPorId(1L);
        assertEquals(1L, encontrado.id());
        assertThrows(ResourceNotFoundException.class, () -> gestorOpcionesRespuesta.obtenerPorId(99L));
    }
}
