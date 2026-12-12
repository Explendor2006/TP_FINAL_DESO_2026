package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IConfiguracionSistemaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICuestionarioDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IEvaluacionDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IFactorDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IPerfilDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IResultadoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.CuestionarioEstadoResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ResponderBloqueRequest;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.model.BloqueCuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.Competencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.CompetenciaRequerida;
import ar.edu.utn.frsf.deso.evaluaciones.model.ConfiguracionSistema;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.Empresa;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.Evaluacion;
import ar.edu.utn.frsf.deso.evaluaciones.model.Factor;
import ar.edu.utn.frsf.deso.evaluaciones.model.OpcionRespuesta;
import ar.edu.utn.frsf.deso.evaluaciones.model.Perfil;
import ar.edu.utn.frsf.deso.evaluaciones.model.Pregunta;
import ar.edu.utn.frsf.deso.evaluaciones.model.RespuestaCandidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.Resultado;
import ar.edu.utn.frsf.deso.evaluaciones.state.EstadoCuestionarioStateFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorCuestionarioTest {

    private static final ZoneId ZONE = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 3, 18, 0);

    @Mock
    private ICuestionarioDAO cuestionarioDAO;
    @Mock
    private IEvaluacionDAO evaluacionDAO;
    @Mock
    private IPerfilDAO perfilDAO;
    @Mock
    private IFactorDAO factorDAO;
    @Mock
    private IResultadoDAO resultadoDAO;
    @Mock
    private IConfiguracionSistemaDAO configuracionDAO;

    private GestorCuestionario gestor;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);
        gestor = new GestorCuestionario(
                cuestionarioDAO, evaluacionDAO, perfilDAO, factorDAO,
                resultadoDAO, configuracionDAO, new EstadoCuestionarioStateFactory(), fixedClock
        );
    }

    @Test
    void obtenerEstadoActual_activoVigente_devuelveInstrucciones() {
        Cuestionario q = crearCuestionario(1L, EstadoCuestionario.ACTIVO, NOW.minusHours(2), null, 0);
        stubEvaluacionYPerfil(q);
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(q));
        when(configuracionDAO.buscarPorParametro(GestorCuestionario.PARAM_TIEMPO_ACTIVO_HORAS))
                .thenReturn(Optional.empty());
        when(configuracionDAO.buscarPorParametro(GestorCuestionario.PARAM_MAX_ACCESOS))
                .thenReturn(Optional.empty());
        when(configuracionDAO.buscarPorParametro(GestorCuestionario.PARAM_INSTRUCCIONES))
                .thenReturn(Optional.of(crearConfig(GestorCuestionario.PARAM_INSTRUCCIONES, "Instrucciones oficiales")));

        CuestionarioEstadoResponse res = gestor.obtenerEstadoActual(1L, true);

        assertEquals("ACTIVO", res.estado());
        assertTrue(res.puedeContinuar());
        assertEquals("Instrucciones oficiales", res.instrucciones());
        assertNull(res.bloqueActual());
    }

    @Test
    void obtenerEstadoActual_activoVencidoPorTiempo_cambiaASinContestar() {
        Cuestionario q = crearCuestionario(1L, EstadoCuestionario.ACTIVO, NOW.minusHours(80), null, 0);
        stubEvaluacionYPerfil(q);
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(q));

        CuestionarioEstadoResponse res = gestor.obtenerEstadoActual(1L, true);

        assertEquals("SIN_CONTESTAR", res.estado());
        assertFalse(res.puedeContinuar());
        verify(cuestionarioDAO).actualizar(q);
    }

    @Test
    void obtenerEstadoActual_enProcesoVencidoPorTiempoMaximo_cambiaAIncompleto() {
        Cuestionario q = crearCuestionario(1L, EstadoCuestionario.EN_PROCESO, NOW.minusHours(3), NOW.minusMinutes(65), 1);
        stubEvaluacionYPerfil(q);
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(q));

        CuestionarioEstadoResponse res = gestor.obtenerEstadoActual(1L, true);

        assertEquals("INCOMPLETO", res.estado());
        assertFalse(res.puedeContinuar());
        verify(cuestionarioDAO).actualizar(q);
    }

    @Test
    void obtenerEstadoActual_enProcesoSuperaAccesos_cambiaAIncompleto() {
        Cuestionario q = crearCuestionario(1L, EstadoCuestionario.EN_PROCESO, NOW.minusHours(1), NOW.minusMinutes(10), 3);
        stubEvaluacionYPerfil(q);
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(q));

        CuestionarioEstadoResponse res = gestor.obtenerEstadoActual(1L, true);

        assertEquals("INCOMPLETO", res.estado());
        assertFalse(res.puedeContinuar());
        verify(cuestionarioDAO).actualizar(q);
    }

    @Test
    void iniciarCuestionario_desdeActivo_generaBloquesAleatoriosYPasaAEnProceso() {
        Cuestionario q = crearCuestionario(1L, EstadoCuestionario.ACTIVO, NOW.minusHours(1), null, 0);
        q.setCantidadPreguntasPorFactor(2);
        q.setCantidadPreguntasPorBloque(3);
        stubEvaluacionYPerfil(q);

        Factor f1 = crearFactor(10L, 2L, "ARQUITECTURA");
        Factor f2 = crearFactor(11L, 2L, "TESTING");
        Pregunta p1 = crearPregunta(101L, 10L, "P1", 10.0, 0.0);
        Pregunta p2 = crearPregunta(102L, 10L, "P2", 10.0, 0.0);
        Pregunta p3 = crearPregunta(103L, 11L, "P3", 10.0, 0.0);
        Pregunta p4 = crearPregunta(104L, 11L, "P4", 10.0, 0.0);

        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(q));
        when(factorDAO.buscarActivosPorCompetencia(2L)).thenReturn(List.of(f1, f2));
        when(cuestionarioDAO.buscarPreguntasActivasPorFactor(10L)).thenReturn(List.of(p1, p2));
        when(cuestionarioDAO.buscarPreguntasActivasPorFactor(11L)).thenReturn(List.of(p3, p4));
        when(cuestionarioDAO.guardarBloques(eq(1L), anyList())).thenAnswer(inv -> {
            List<BloqueCuestionario> bls = inv.getArgument(1);
            long idB = 1L;
            for (BloqueCuestionario b : bls) {
                b.setId(idB++);
            }
            return true;
        });
        when(cuestionarioDAO.buscarPreguntasPorIds(any())).thenReturn(List.of(p1, p2, p3, p4));

        CuestionarioEstadoResponse res = gestor.iniciarCuestionario(1L);

        assertEquals("EN_PROCESO", res.estado());
        assertEquals(2, res.totalBloques()); // 4 preguntas en bloques de 3 -> 2 bloques (3 + 1)
        assertEquals(1, res.numeroBloqueActual());
        assertEquals(1, res.cantidadAccesos());
        assertNotNull(res.bloqueActual());
        assertEquals(3, res.bloqueActual().preguntas().size());
        verify(cuestionarioDAO).guardarBloques(eq(1L), anyList());
        verify(cuestionarioDAO).actualizar(q);
    }

    @Test
    void responderBloque_ultimoBloque_calculaPuntajeExactoPorFactorYCompetenciaYCompleta() {
        Cuestionario q = crearCuestionario(1L, EstadoCuestionario.EN_PROCESO, NOW.minusHours(1), NOW.minusMinutes(15), 1);
        q.setCantidadPreguntasPorFactor(2);
        stubEvaluacionYPerfil(q);

        Factor f1 = crearFactor(10L, 2L, "ARQUITECTURA");
        Factor f2 = crearFactor(11L, 2L, "TESTING");
        // Factor 10: p1=10.0 + p2=6.0 -> factor = 16 / 2 = 8.0
        // Factor 11: p3=4.0 + p4=8.0 -> factor = 12 / 2 = 6.0
        // Competencia 2: promedio(8.0, 6.0) = 7.0
        Pregunta p1 = crearPregunta(101L, 10L, "P1", 10.0, 0.0);
        Pregunta p2 = crearPregunta(102L, 10L, "P2", 6.0, 4.0);
        Pregunta p3 = crearPregunta(103L, 11L, "P3", 4.0, 6.0);
        Pregunta p4 = crearPregunta(104L, 11L, "P4", 8.0, 2.0);

        BloqueCuestionario bloque1 = crearBloque(10L, 1, true,
                crearResp(1L, 101L, 1011L, 1),
                crearResp(2L, 102L, 1021L, 2));
        BloqueCuestionario bloque2 = crearBloque(20L, 2, false,
                crearResp(3L, 103L, null, 1),
                crearResp(4L, 104L, null, 2));

        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(q));
        when(cuestionarioDAO.buscarBloquesPorCuestionario(1L)).thenReturn(List.of(bloque1, bloque2));
        when(cuestionarioDAO.buscarPreguntasPorIds(any())).thenAnswer(inv -> {
            Collection<Long> ids = inv.getArgument(0);
            return List.of(p1, p2, p3, p4).stream().filter(p -> ids.contains(p.getId())).toList();
        });
        when(factorDAO.buscarActivosPorCompetencia(2L)).thenReturn(List.of(f1, f2));

        ResponderBloqueRequest req = new ResponderBloqueRequest(List.of(
                new ResponderBloqueRequest.RespuestaItemRequest(103L, 1031L), // 4.0
                new ResponderBloqueRequest.RespuestaItemRequest(104L, 1041L)  // 8.0
        ));

        CuestionarioEstadoResponse res = gestor.responderBloque(1L, 20L, req);

        assertEquals("COMPLETO", res.estado());
        assertFalse(res.puedeContinuar());
        assertEquals(100.0, res.porcentajeAvance());

        ArgumentCaptor<Resultado> resCaptor = ArgumentCaptor.forClass(Resultado.class);
        verify(resultadoDAO).insertar(resCaptor.capture());
        Resultado guardado = resCaptor.getValue();
        assertEquals(1, guardado.getCompetencias().size());
        assertEquals(7.0, guardado.getCompetencias().get(0).getPuntajeObtenido(), 0.001);
        assertEquals(2, guardado.getCompetencias().get(0).getFactores().size());
        assertEquals(8.0, guardado.getCompetencias().get(0).getFactores().get(0).getPuntajeObtenido(), 0.001);
        assertEquals(6.0, guardado.getCompetencias().get(0).getFactores().get(1).getPuntajeObtenido(), 0.001);
    }

    @Test
    void responderBloque_conPreguntaFaltante_lanzaBusinessException() {
        Cuestionario q = crearCuestionario(1L, EstadoCuestionario.EN_PROCESO, NOW.minusHours(1), NOW.minusMinutes(10), 1);
        stubEvaluacionYPerfil(q);

        Pregunta p1 = crearPregunta(101L, 10L, "PREGUNTA 1", 10.0, 0.0);
        Pregunta p2 = crearPregunta(102L, 10L, "PREGUNTA 2", 10.0, 0.0);
        BloqueCuestionario bloque1 = crearBloque(10L, 1, false,
                crearResp(1L, 101L, null, 1),
                crearResp(2L, 102L, null, 2));

        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(q));
        when(cuestionarioDAO.buscarBloquesPorCuestionario(1L)).thenReturn(List.of(bloque1));
        when(cuestionarioDAO.buscarPreguntasPorIds(any())).thenReturn(List.of(p1, p2));

        ResponderBloqueRequest incompleto = new ResponderBloqueRequest(List.of(
                new ResponderBloqueRequest.RespuestaItemRequest(101L, 1011L)
        ));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> gestor.responderBloque(1L, 10L, incompleto));
        assertTrue(ex.getMessage().contains("PREGUNTA 2"));
    }

    @Test
    void responderBloque_intentarVolverABloqueAnterior_lanzaBusinessException() {
        Cuestionario q = crearCuestionario(1L, EstadoCuestionario.EN_PROCESO, NOW.minusHours(1), NOW.minusMinutes(10), 1);
        stubEvaluacionYPerfil(q);

        BloqueCuestionario bloque1 = crearBloque(10L, 1, true, crearResp(1L, 101L, 1011L, 1));
        BloqueCuestionario bloque2 = crearBloque(20L, 2, false, crearResp(2L, 102L, null, 1));

        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(q));
        when(cuestionarioDAO.buscarBloquesPorCuestionario(1L)).thenReturn(List.of(bloque1, bloque2));

        ResponderBloqueRequest req = new ResponderBloqueRequest(List.of(
                new ResponderBloqueRequest.RespuestaItemRequest(101L, 1011L)
        ));

        assertThrows(BusinessException.class, () -> gestor.responderBloque(1L, 10L, req));
    }

    @Test
    void responderBloque_enEstadoActivoOCompleto_lanzaBusinessExceptionPorPatronState() {
        Cuestionario activo = crearCuestionario(1L, EstadoCuestionario.ACTIVO, NOW.minusHours(1), null, 0);
        stubEvaluacionYPerfil(activo);
        when(cuestionarioDAO.buscarPorId(1L)).thenReturn(Optional.of(activo));

        ResponderBloqueRequest req = new ResponderBloqueRequest(List.of(
                new ResponderBloqueRequest.RespuestaItemRequest(101L, 1011L)
        ));

        assertThrows(BusinessException.class, () -> gestor.responderBloque(1L, 10L, req));
    }

    private void stubEvaluacionYPerfil(Cuestionario q) {
        Evaluacion ev = new Evaluacion();
        ev.setId(q.getIdEvaluacion());
        ev.setIdPerfil(1L);

        Competencia comp = new Competencia();
        comp.setId(2L);
        comp.setNombre("INGENIERIA DE SOFTWARE");

        CompetenciaRequerida cr = new CompetenciaRequerida();
        cr.setCompetencia(comp);
        cr.setPuntajeMinimo(7.0);

        Perfil perfil = new Perfil();
        perfil.setId(1L);
        perfil.setNombre("DEV SENIOR");
        perfil.setEmpresa(new Empresa(1L, "TECHCORP"));
        perfil.setCompetenciasRequeridas(List.of(cr));

        when(evaluacionDAO.buscarPorId(q.getIdEvaluacion())).thenReturn(Optional.of(ev));
        when(perfilDAO.buscarPorId(1L)).thenReturn(Optional.of(perfil));
    }

    private static Cuestionario crearCuestionario(Long id, EstadoCuestionario estado,
                                                  LocalDateTime creacion, LocalDateTime inicio, int accesos) {
        Cuestionario q = new Cuestionario();
        q.setId(id);
        q.setIdEvaluacion(100L);
        q.setIdCandidato(1L);
        q.setEstado(estado);
        q.setFechaCreacion(creacion);
        q.setFechaInicio(inicio);
        q.setTiempoMaximo(60);
        q.setCantidadPreguntasPorFactor(2);
        q.setCantidadPreguntasPorBloque(3);
        q.setCantidadAccesos(accesos);
        return q;
    }

    private static Factor crearFactor(Long id, Long idComp, String nombre) {
        Factor f = new Factor();
        f.setId(id);
        f.setIdCompetencia(idComp);
        f.setNombre(nombre);
        f.setActivo(true);
        return f;
    }

    private static Pregunta crearPregunta(Long id, Long idFactor, String nombre, double pts1, double pts2) {
        Pregunta p = new Pregunta();
        p.setId(id);
        p.setIdFactor(idFactor);
        p.setNombre(nombre);
        p.setEnunciado("Enunciado " + nombre);
        p.setActiva(true);

        OpcionRespuesta o1 = new OpcionRespuesta();
        o1.setId(id * 10 + 1);
        o1.setIdPregunta(id);
        o1.setOrden(1);
        o1.setTexto("Opcion A");
        o1.setPuntaje(pts1);

        OpcionRespuesta o2 = new OpcionRespuesta();
        o2.setId(id * 10 + 2);
        o2.setIdPregunta(id);
        o2.setOrden(2);
        o2.setTexto("Opcion B");
        o2.setPuntaje(pts2);

        p.setOpciones(List.of(o1, o2));
        return p;
    }

    private static BloqueCuestionario crearBloque(Long id, int num, boolean completado, RespuestaCandidato... resps) {
        BloqueCuestionario b = new BloqueCuestionario();
        b.setId(id);
        b.setNumero(num);
        b.setCompletado(completado);
        b.setRespuestas(List.of(resps));
        return b;
    }

    private static RespuestaCandidato crearResp(Long id, Long idPregunta, Long idOpcion, int orden) {
        RespuestaCandidato r = new RespuestaCandidato();
        r.setId(id);
        r.setIdPregunta(idPregunta);
        r.setIdOpcionSeleccionada(idOpcion);
        r.setOrden(orden);
        return r;
    }

    private static ConfiguracionSistema crearConfig(String param, String val) {
        ConfiguracionSistema c = new ConfiguracionSistema();
        c.setParametro(param);
        c.setValor(val);
        return c;
    }
}
