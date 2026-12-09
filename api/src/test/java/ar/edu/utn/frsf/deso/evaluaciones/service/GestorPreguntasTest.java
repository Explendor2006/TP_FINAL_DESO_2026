package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.dao.ICompetenciaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IFactorDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IGrupoOpcionRespuestaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IPreguntaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaPreguntaRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ModificarPreguntaRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.PonderacionOpcionRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.PreguntaResponse;
import ar.edu.utn.frsf.deso.evaluaciones.event.EntidadAuditadaEvent;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.exception.ResourceNotFoundException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Competencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.Factor;
import ar.edu.utn.frsf.deso.evaluaciones.model.GrupoOpcionRespuesta;
import ar.edu.utn.frsf.deso.evaluaciones.model.ItemOpcionRespuesta;
import ar.edu.utn.frsf.deso.evaluaciones.model.OpcionRespuesta;
import ar.edu.utn.frsf.deso.evaluaciones.model.Pregunta;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoPregunta;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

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
class GestorPreguntasTest {

    @Mock
    private IPreguntaDAO preguntaDAO;

    @Mock
    private IFactorDAO factorDAO;

    @Mock
    private ICompetenciaDAO competenciaDAO;

    @Mock
    private IGrupoOpcionRespuestaDAO grupoOpcionDAO;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private GestorPreguntas gestorPreguntas;

    @Test
    void buscarPreguntas_delegaEnDaoYEnriqueceNombres() {
        Factor f = crearFactor(1L, 10L, "FACTOR A");
        Competencia c = crearCompetencia(10L, "COMPETENCIA X");
        GrupoOpcionRespuesta g = crearGrupoVF(2L);
        Pregunta p = crearPregunta(100L, 1L, 2L, "PREGUNTA 1", "ENUNCIADO 1", true);

        when(preguntaDAO.buscarPorFiltros("COMP", "FAC", "PREG")).thenReturn(List.of(p));
        when(factorDAO.buscarPorFiltros(null, null)).thenReturn(List.of(f));
        when(competenciaDAO.buscarActivas()).thenReturn(List.of(c));
        when(grupoOpcionDAO.buscarPorNombre(null)).thenReturn(List.of(g));

        List<PreguntaResponse> res = gestorPreguntas.buscarPreguntas("COMP", "FAC", "PREG");

        assertEquals(1, res.size());
        assertEquals("FACTOR A", res.get(0).factorNombre());
        assertEquals("COMPETENCIA X", res.get(0).competenciaNombre());
        assertEquals("VERDADERO / FALSO", res.get(0).grupoOpcionNombre());
    }

    @Test
    void altaPregunta_conDatosValidosYPonderacionesSumando10_insertaCorrectamente() {
        Factor f = crearFactor(1L, 10L, "FACTOR A");
        Competencia c = crearCompetencia(10L, "COMPETENCIA X");
        GrupoOpcionRespuesta g = crearGrupoVF(2L);

        when(factorDAO.buscarPorFiltros(null, null)).thenReturn(List.of(f));
        when(competenciaDAO.buscarPorId(10L)).thenReturn(Optional.of(c));
        when(grupoOpcionDAO.buscarPorId(2L)).thenReturn(Optional.of(g));
        when(preguntaDAO.buscarPorNombreYFactor(1L, "PREGUNTA NUEVA")).thenReturn(Optional.empty());
        when(preguntaDAO.buscarPorFiltros(null, null, null)).thenReturn(List.of());
        doAnswer(inv -> {
            Pregunta p = inv.getArgument(0);
            p.setId(55L);
            return true;
        }).when(preguntaDAO).insertar(any(Pregunta.class));

        AltaPreguntaRequest req = new AltaPreguntaRequest(
                1L, 2L, " pregunta nueva ", " enunciado nuevo ", " desc ", TipoPregunta.SINGLE_CHOICE,
                List.of(new PonderacionOpcionRequest(1, 10.0), new PonderacionOpcionRequest(2, 0.0))
        );

        PreguntaResponse resp = gestorPreguntas.altaPregunta(req);

        assertEquals(55L, resp.id());
        assertEquals("PREGUNTA NUEVA", resp.nombre());
        assertEquals(2, resp.opciones().size());
        verify(preguntaDAO).insertar(any(Pregunta.class));
    }

    @Test
    void altaPregunta_sumaDistintaDe10OPonderacionNegativa_lanzaBusinessException() {
        Factor f = crearFactor(1L, 10L, "FACTOR A");
        GrupoOpcionRespuesta g = crearGrupoVF(2L);

        when(factorDAO.buscarPorFiltros(null, null)).thenReturn(List.of(f));
        when(grupoOpcionDAO.buscarPorId(2L)).thenReturn(Optional.of(g));
        when(preguntaDAO.buscarPorNombreYFactor(1L, "PREG")).thenReturn(Optional.empty());
        when(preguntaDAO.buscarPorFiltros(null, null, null)).thenReturn(List.of());

        AltaPreguntaRequest reqSumaIncorrecta = new AltaPreguntaRequest(
                1L, 2L, "PREG", "ENUN", null, TipoPregunta.SINGLE_CHOICE,
                List.of(new PonderacionOpcionRequest(1, 6.0), new PonderacionOpcionRequest(2, 2.0))
        );
        assertThrows(BusinessException.class, () -> gestorPreguntas.altaPregunta(reqSumaIncorrecta));

        AltaPreguntaRequest reqNegativa = new AltaPreguntaRequest(
                1L, 2L, "PREG", "ENUN", null, TipoPregunta.SINGLE_CHOICE,
                List.of(new PonderacionOpcionRequest(1, -1.0), new PonderacionOpcionRequest(2, 11.0))
        );
        assertThrows(BusinessException.class, () -> gestorPreguntas.altaPregunta(reqNegativa));
    }

    @Test
    void altaPregunta_nombreOEnunciadoDuplicado_lanzaBusinessException() {
        Factor f = crearFactor(1L, 10L, "FACTOR A");
        GrupoOpcionRespuesta g = crearGrupoVF(2L);
        Pregunta existente = crearPregunta(9L, 1L, 2L, "DUPLICADA", "ENUNCIADO EXISTENTE", true);

        when(factorDAO.buscarPorFiltros(null, null)).thenReturn(List.of(f));
        when(grupoOpcionDAO.buscarPorId(2L)).thenReturn(Optional.of(g));
        when(preguntaDAO.buscarPorNombreYFactor(1L, "DUPLICADA")).thenReturn(Optional.of(existente));

        AltaPreguntaRequest reqNombreDup = new AltaPreguntaRequest(
                1L, 2L, "duplicada", "OTRO ENUNCIADO", null, TipoPregunta.SINGLE_CHOICE,
                List.of(new PonderacionOpcionRequest(1, 10.0), new PonderacionOpcionRequest(2, 0.0))
        );
        assertThrows(BusinessException.class, () -> gestorPreguntas.altaPregunta(reqNombreDup));

        when(preguntaDAO.buscarPorNombreYFactor(1L, "OTRO NOMBRE")).thenReturn(Optional.empty());
        when(preguntaDAO.buscarPorFiltros(null, null, null)).thenReturn(List.of(existente));

        AltaPreguntaRequest reqEnunciadoDup = new AltaPreguntaRequest(
                1L, 2L, "otro nombre", "enunciado existente", null, TipoPregunta.SINGLE_CHOICE,
                List.of(new PonderacionOpcionRequest(1, 10.0), new PonderacionOpcionRequest(2, 0.0))
        );
        assertThrows(BusinessException.class, () -> gestorPreguntas.altaPregunta(reqEnunciadoDup));
    }

    @Test
    void modificarPregunta_validaYActualizaCorrectamente() {
        Factor f = crearFactor(1L, 10L, "FACTOR A");
        Competencia c = crearCompetencia(10L, "COMPETENCIA X");
        GrupoOpcionRespuesta g = crearGrupoVF(2L);
        Pregunta existente = crearPregunta(100L, 1L, 2L, "PREGUNTA 1", "ENUNCIADO 1", true);

        when(preguntaDAO.buscarPorId(100L)).thenReturn(Optional.of(existente));
        when(factorDAO.buscarPorFiltros(null, null)).thenReturn(List.of(f));
        when(competenciaDAO.buscarPorId(10L)).thenReturn(Optional.of(c));
        when(grupoOpcionDAO.buscarPorId(2L)).thenReturn(Optional.of(g));
        when(preguntaDAO.buscarPorNombreYFactor(1L, "PREGUNTA EDITADA")).thenReturn(Optional.empty());
        when(preguntaDAO.buscarPorFiltros(null, null, null)).thenReturn(List.of(existente));
        when(preguntaDAO.actualizar(any(Pregunta.class))).thenReturn(true);

        ModificarPreguntaRequest req = new ModificarPreguntaRequest(
                2L, " pregunta editada ", " enunciado editado ", " nueva desc ",
                TipoPregunta.SINGLE_CHOICE,
                List.of(new PonderacionOpcionRequest(1, 0.0), new PonderacionOpcionRequest(2, 10.0))
        );

        PreguntaResponse resp = gestorPreguntas.modificarPregunta(100L, req);

        assertEquals("PREGUNTA EDITADA", resp.nombre());
        assertEquals("ENUNCIADO EDITADO", resp.enunciado());
        verify(preguntaDAO).actualizar(any(Pregunta.class));
    }

    @Test
    void bajaPregunta_daBajaLogicaYPublicaEventoAuditoria() {
        Pregunta existente = crearPregunta(100L, 1L, 2L, "PREGUNTA 1", "ENUNCIADO 1", true);
        when(preguntaDAO.buscarPorId(100L)).thenReturn(Optional.of(existente));
        when(preguntaDAO.bajaLogica(100L)).thenReturn(true);

        gestorPreguntas.bajaPregunta(100L, 1L);

        verify(preguntaDAO).bajaLogica(100L);
        ArgumentCaptor<EntidadAuditadaEvent> captor = ArgumentCaptor.forClass(EntidadAuditadaEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        EntidadAuditadaEvent evento = captor.getValue();
        assertEquals(1L, evento.idUsuario());
        assertEquals("BAJA", evento.accion());
        assertEquals("PREGUNTA", evento.entidad());
        assertTrue(evento.detalle().contains("100"));
    }

    @Test
    void bajaPregunta_inexistenteOInactiva_lanzaExcepcion() {
        when(preguntaDAO.buscarPorId(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> gestorPreguntas.bajaPregunta(999L, 1L));

        Pregunta inactiva = crearPregunta(101L, 1L, 2L, "INACTIVA", "ENUN", false);
        when(preguntaDAO.buscarPorId(101L)).thenReturn(Optional.of(inactiva));
        assertThrows(BusinessException.class, () -> gestorPreguntas.bajaPregunta(101L, 1L));
    }

    private Factor crearFactor(Long id, Long idCompetencia, String nombre) {
        Factor f = new Factor();
        f.setId(id);
        f.setIdCompetencia(idCompetencia);
        f.setNombre(nombre);
        f.setActivo(true);
        return f;
    }

    private Competencia crearCompetencia(Long id, String nombre) {
        Competencia c = new Competencia();
        c.setId(id);
        c.setNombre(nombre);
        c.setActivo(true);
        return c;
    }

    private GrupoOpcionRespuesta crearGrupoVF(Long id) {
        GrupoOpcionRespuesta g = new GrupoOpcionRespuesta();
        g.setId(id);
        g.setNombre("VERDADERO / FALSO");
        g.setActivo(true);
        ItemOpcionRespuesta i1 = new ItemOpcionRespuesta();
        i1.setOrden(1);
        i1.setDescripcion("VERDADERO");
        ItemOpcionRespuesta i2 = new ItemOpcionRespuesta();
        i2.setOrden(2);
        i2.setDescripcion("FALSO");
        g.setItems(List.of(i1, i2));
        return g;
    }

    private Pregunta crearPregunta(Long id, Long idFactor, Long idGrupo, String nombre, String enunciado, boolean activa) {
        Pregunta p = new Pregunta();
        p.setId(id);
        p.setIdFactor(idFactor);
        p.setIdGrupoOpcion(idGrupo);
        p.setNombre(nombre);
        p.setEnunciado(enunciado);
        p.setTipo(TipoPregunta.SINGLE_CHOICE);
        p.setActiva(activa);
        OpcionRespuesta o1 = new OpcionRespuesta();
        o1.setOrden(1);
        o1.setTexto("VERDADERO");
        o1.setPuntaje(10.0);
        p.setOpciones(List.of(o1));
        return p;
    }
}
