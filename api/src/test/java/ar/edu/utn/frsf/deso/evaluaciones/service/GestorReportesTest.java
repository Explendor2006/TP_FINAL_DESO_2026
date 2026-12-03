package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.dao.ICandidatoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICuestionarioDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IEvaluacionDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IPerfilDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IResultadoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.EvaluacionResumenDTO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.OrdenMeritoResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.PuestoResumenOrdenMeritoDTO;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Candidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.Empresa;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.Evaluacion;
import ar.edu.utn.frsf.deso.evaluaciones.model.Perfil;
import ar.edu.utn.frsf.deso.evaluaciones.model.Resultado;
import ar.edu.utn.frsf.deso.evaluaciones.model.ResultadoCompetencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoDocumento;
import ar.edu.utn.frsf.deso.evaluaciones.strategy.OrdenMeritoPorPorcentajeLogroStrategy;
import ar.edu.utn.frsf.deso.evaluaciones.strategy.OrdenMeritoPorPuntajeTotalStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorReportesTest {

    @Mock
    private IPerfilDAO perfilDAO;
    @Mock
    private IEvaluacionDAO evaluacionDAO;
    @Mock
    private ICuestionarioDAO cuestionarioDAO;
    @Mock
    private ICandidatoDAO candidatoDAO;
    @Mock
    private IResultadoDAO resultadoDAO;

    private GestorReportes gestor;

    @BeforeEach
    void setUp() {
        gestor = new GestorReportes(
                perfilDAO, evaluacionDAO, cuestionarioDAO, candidatoDAO, resultadoDAO,
                List.of(new OrdenMeritoPorPuntajeTotalStrategy(), new OrdenMeritoPorPorcentajeLogroStrategy())
        );
    }

    @Test
    void buscarPuestos_filtraPorCriterioContieneYCalculaTotales() {
        Perfil p1 = crearPerfil(1L, "PUE-DEV", "DESARROLLADOR BACKEND", "TECHCORP");
        Perfil p2 = crearPerfil(2L, "PUE-PM", "LIDER DE PROYECTOS", "INNOVASOFT");
        Evaluacion ev1 = crearEvaluacion(10L, 1L, "EVAL-001");
        Cuestionario q1 = crearCuestionario(100L, 10L, 1L, EstadoCuestionario.COMPLETO);
        Cuestionario q2 = crearCuestionario(101L, 10L, 2L, EstadoCuestionario.ACTIVO);

        when(perfilDAO.buscarActivos()).thenReturn(List.of(p1, p2));
        when(evaluacionDAO.buscarPorPerfil(1L)).thenReturn(List.of(ev1));
        when(cuestionarioDAO.buscarPorEvaluacion(10L)).thenReturn(List.of(q1, q2));

        List<PuestoResumenOrdenMeritoDTO> res = gestor.buscarPuestos(null, "backend", "tech");

        assertEquals(1, res.size());
        assertEquals(2, res.get(0).cantidadCandidatos());
        assertEquals(1, res.get(0).evaluacionesCompletas());
    }

    @Test
    void obtenerEvaluacionesPorPuesto_devuelveResumenCorrecto() {
        Perfil p1 = crearPerfil(1L, "PUE-DEV", "DESARROLLADOR", "TECHCORP");
        Evaluacion ev1 = crearEvaluacion(10L, 1L, "EVAL-001");
        Cuestionario q1 = crearCuestionario(100L, 10L, 1L, EstadoCuestionario.COMPLETO);

        when(perfilDAO.buscarPorId(1L)).thenReturn(Optional.of(p1));
        when(evaluacionDAO.buscarPorPerfil(1L)).thenReturn(List.of(ev1));
        when(cuestionarioDAO.buscarPorEvaluacion(10L)).thenReturn(List.of(q1));

        List<EvaluacionResumenDTO> res = gestor.obtenerEvaluacionesPorPuesto(1L);

        assertEquals(1, res.size());
        assertEquals("EVAL-001", res.get(0).nroEvaluacion());
        assertEquals(1, res.get(0).evaluacionesCompletas());
    }

    @Test
    void emitirOrdenMerito_estrategiaPuntajeTotal_clasificaEnTresGruposYOrdenaDescendente() {
        Perfil p1 = crearPerfil(1L, "PUE-DEV", "DESARROLLADOR", "TECHCORP");
        Evaluacion ev1 = crearEvaluacion(10L, 1L, "EVAL-001");

        Cuestionario qAprobado1 = crearCuestionario(101L, 10L, 1L, EstadoCuestionario.COMPLETO);
        Cuestionario qAprobado2 = crearCuestionario(102L, 10L, 2L, EstadoCuestionario.COMPLETO);
        Cuestionario qNoAlcanza = crearCuestionario(103L, 10L, 3L, EstadoCuestionario.COMPLETO);
        Cuestionario qIncompleto = crearCuestionario(104L, 10L, 4L, EstadoCuestionario.INCOMPLETO);

        when(perfilDAO.buscarPorId(1L)).thenReturn(Optional.of(p1));
        when(evaluacionDAO.buscarPorPerfil(1L)).thenReturn(List.of(ev1));
        when(cuestionarioDAO.buscarPorEvaluacion(10L))
                .thenReturn(List.of(qAprobado1, qAprobado2, qNoAlcanza, qIncompleto));

        when(candidatoDAO.buscarPorId(1L)).thenReturn(Optional.of(crearCandidato(1L, "GOMEZ", "MARIA")));
        when(candidatoDAO.buscarPorId(2L)).thenReturn(Optional.of(crearCandidato(2L, "PEREZ", "JUAN")));
        when(candidatoDAO.buscarPorId(3L)).thenReturn(Optional.of(crearCandidato(3L, "RODRIGUEZ", "LUCAS")));
        when(candidatoDAO.buscarPorId(4L)).thenReturn(Optional.of(crearCandidato(4L, "FERNANDEZ", "SOFIA")));

        // Maria: 10.0 (req 7.0) + 3.0 (req 2.5) = 13.0 -> alcanza
        when(resultadoDAO.buscarPorCuestionario(101L)).thenReturn(Optional.of(crearResultado(101L, 10.0, 7.0, 3.0, 2.5)));
        // Juan: 9.0 (req 7.0) + 5.0 (req 2.5) = 14.0 -> alcanza y supera a Maria
        when(resultadoDAO.buscarPorCuestionario(102L)).thenReturn(Optional.of(crearResultado(102L, 9.0, 7.0, 5.0, 2.5)));
        // Lucas: 5.0 (req 7.0) + 4.0 (req 2.5) = 9.0 -> NO alcanza minimo en comp 1
        when(resultadoDAO.buscarPorCuestionario(103L)).thenReturn(Optional.of(crearResultado(103L, 5.0, 7.0, 4.0, 2.5)));

        OrdenMeritoResponse resp = gestor.emitirOrdenMerito(1L, null, "PUNTAJE_TOTAL");

        assertEquals("TODAS", resp.evaluacionesIncluidas());
        assertEquals("PUNTAJE_TOTAL", resp.criterioOrdenamiento());

        assertEquals(2, resp.ordenDeMerito().size());
        assertEquals(1, resp.ordenDeMerito().get(0).posicion());
        assertEquals("PEREZ", resp.ordenDeMerito().get(0).apellido());
        assertEquals(14.0, resp.ordenDeMerito().get(0).puntajeObtenido());
        assertEquals(2, resp.ordenDeMerito().get(1).posicion());
        assertEquals("GOMEZ", resp.ordenDeMerito().get(1).apellido());

        assertEquals(1, resp.completosSinMinimos().size());
        assertEquals("RODRIGUEZ", resp.completosSinMinimos().get(0).apellido());
        assertNull(resp.completosSinMinimos().get(0).posicion());

        assertEquals(1, resp.otrosEstados().size());
        assertEquals("FERNANDEZ", resp.otrosEstados().get(0).apellido());
        assertNull(resp.otrosEstados().get(0).puntajeObtenido());
    }

    @Test
    void emitirOrdenMerito_estrategiaPorcentajeLogro_ordenaPorLogroPromedio() {
        Perfil p1 = crearPerfil(1L, "PUE-DEV", "DESARROLLADOR", "TECHCORP");
        Evaluacion ev1 = crearEvaluacion(10L, 1L, "EVAL-001");
        Cuestionario q1 = crearCuestionario(101L, 10L, 1L, EstadoCuestionario.COMPLETO);
        Cuestionario q2 = crearCuestionario(102L, 10L, 2L, EstadoCuestionario.COMPLETO);

        when(perfilDAO.buscarPorId(1L)).thenReturn(Optional.of(p1));
        when(evaluacionDAO.buscarPorPerfil(1L)).thenReturn(List.of(ev1));
        when(cuestionarioDAO.buscarPorEvaluacion(10L)).thenReturn(List.of(q1, q2));
        when(candidatoDAO.buscarPorId(1L)).thenReturn(Optional.of(crearCandidato(1L, "ALTO_PUNTAJE", "UNO")));
        when(candidatoDAO.buscarPorId(2L)).thenReturn(Optional.of(crearCandidato(2L, "ALTO_LOGRO", "DOS")));

        // q1: 10/8 (125%) y 3/2.5 (120%) -> total 13.0, logro prom 122.5%
        when(resultadoDAO.buscarPorCuestionario(101L)).thenReturn(Optional.of(crearResultado(101L, 10.0, 8.0, 3.0, 2.5)));
        // q2: 8/8 (100%) y 4.5/2.5 (180%) -> total 12.5, logro prom 140%
        when(resultadoDAO.buscarPorCuestionario(102L)).thenReturn(Optional.of(crearResultado(102L, 8.0, 8.0, 4.5, 2.5)));

        OrdenMeritoResponse resp = gestor.emitirOrdenMerito(1L, List.of(10L), "PORCENTAJE_LOGRO");

        assertEquals("PORCENTAJE_LOGRO", resp.criterioOrdenamiento());
        assertEquals("ALTO_LOGRO", resp.ordenDeMerito().get(0).apellido());
        assertEquals("ALTO_PUNTAJE", resp.ordenDeMerito().get(1).apellido());
    }

    @Test
    void emitirOrdenMerito_puestoSinEvaluacionesOCriterioInvalido_lanzaBusinessException() {
        Perfil p1 = crearPerfil(1L, "PUE-DEV", "DESARROLLADOR", "TECHCORP");
        when(perfilDAO.buscarPorId(1L)).thenReturn(Optional.of(p1));
        when(evaluacionDAO.buscarPorPerfil(1L)).thenReturn(List.of());

        assertThrows(BusinessException.class, () -> gestor.emitirOrdenMerito(1L, null, null));

        Evaluacion ev1 = crearEvaluacion(10L, 1L, "EVAL-001");
        when(evaluacionDAO.buscarPorPerfil(1L)).thenReturn(List.of(ev1));
        assertThrows(BusinessException.class, () -> gestor.emitirOrdenMerito(1L, null, "CRITERIO_INEXISTENTE"));
    }

    private static Perfil crearPerfil(Long id, String codigo, String nombre, String empresa) {
        Perfil p = new Perfil();
        p.setId(id);
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setActivo(true);
        p.setEmpresa(new Empresa(1L, empresa));
        return p;
    }

    private static Evaluacion crearEvaluacion(Long id, Long idPerfil, String nro) {
        Evaluacion e = new Evaluacion();
        e.setId(id);
        e.setIdPerfil(idPerfil);
        e.setNroEvaluacion(nro);
        e.setFechaCreacion(LocalDateTime.of(2026, 12, 2, 10, 0));
        return e;
    }

    private static Cuestionario crearCuestionario(Long id, Long idEval, Long idCand, EstadoCuestionario estado) {
        Cuestionario q = new Cuestionario();
        q.setId(id);
        q.setIdEvaluacion(idEval);
        q.setIdCandidato(idCand);
        q.setEstado(estado);
        q.setFechaInicio(LocalDateTime.of(2026, 12, 2, 11, 0));
        q.setFechaFin(estado == EstadoCuestionario.COMPLETO ? LocalDateTime.of(2026, 12, 2, 11, 25) : null);
        q.setFechaUltimoAcceso(LocalDateTime.of(2026, 12, 2, 11, 20));
        q.setCantidadAccesos(1);
        return q;
    }

    private static Candidato crearCandidato(Long id, String apellido, String nombre) {
        Candidato c = new Candidato();
        c.setId(id);
        c.setApellido(apellido);
        c.setNombre(nombre);
        c.setTipoDocumento(TipoDocumento.DNI);
        c.setNroDocumento("3500000" + id);
        return c;
    }

    private static Resultado crearResultado(Long idCuest, double obt1, double req1, double obt2, double req2) {
        ResultadoCompetencia rc1 = new ResultadoCompetencia();
        rc1.setIdCompetencia(1L);
        rc1.setPuntajeObtenido(obt1);
        rc1.setPuntajeRequerido(req1);

        ResultadoCompetencia rc2 = new ResultadoCompetencia();
        rc2.setIdCompetencia(2L);
        rc2.setPuntajeObtenido(obt2);
        rc2.setPuntajeRequerido(req2);

        Resultado r = new Resultado();
        r.setIdCuestionario(idCuest);
        r.setCompetencias(List.of(rc1, rc2));
        return r;
    }
}
