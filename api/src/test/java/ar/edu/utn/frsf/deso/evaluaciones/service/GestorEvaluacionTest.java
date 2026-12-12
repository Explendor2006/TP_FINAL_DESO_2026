package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.adapter.AdaptadorExcel;
import ar.edu.utn.frsf.deso.evaluaciones.adapter.IExportadorResultados;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICandidatoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IConfiguracionSistemaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICuestionarioDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IEvaluacionDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IFactorDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IPerfilDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.CrearEvaluacionRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.EvaluacionResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ValidacionCandidatosResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ValidacionCompetenciasResponse;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.exception.ResourceNotFoundException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Candidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.Competencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.CompetenciaRequerida;
import ar.edu.utn.frsf.deso.evaluaciones.model.ConfiguracionSistema;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.Empresa;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.Evaluacion;
import ar.edu.utn.frsf.deso.evaluaciones.model.Factor;
import ar.edu.utn.frsf.deso.evaluaciones.model.Perfil;
import ar.edu.utn.frsf.deso.evaluaciones.model.Pregunta;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoDocumento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorEvaluacionTest {

    @Mock
    private ICandidatoDAO candidatoDAO;
    @Mock
    private IPerfilDAO perfilDAO;
    @Mock
    private IFactorDAO factorDAO;
    @Mock
    private IEvaluacionDAO evaluacionDAO;
    @Mock
    private ICuestionarioDAO cuestionarioDAO;
    @Mock
    private IConfiguracionSistemaDAO configuracionDAO;

    private IExportadorResultados exportador;
    private GestorEvaluacion gestor;

    @BeforeEach
    void setUp() {
        exportador = new AdaptadorExcel();
        gestor = new GestorEvaluacion(
                candidatoDAO, perfilDAO, factorDAO, evaluacionDAO,
                cuestionarioDAO, configuracionDAO, exportador
        );
    }

    @Test
    void validarCandidatos_todosHabilitados_devuelveValidosTrue() {
        Candidato c1 = crearCandidato(1L, "1001", "PEREZ", "JUAN", "35111222");
        when(candidatoDAO.buscarPorId(1L)).thenReturn(Optional.of(c1));
        when(cuestionarioDAO.buscarActivoPorCandidato(1L)).thenReturn(Optional.empty());

        ValidacionCandidatosResponse res = gestor.validarCandidatos(List.of(1L));

        assertTrue(res.validos());
        assertTrue(res.candidatosConCuestionarioActivo().isEmpty());
    }

    @Test
    void validarCandidatos_conCuestionarioActivo_devuelveBloqueados() {
        Candidato c1 = crearCandidato(1L, "1001", "PEREZ", "JUAN", "35111222");
        Cuestionario q = new Cuestionario();
        q.setId(10L);
        q.setEstado(EstadoCuestionario.EN_PROCESO);

        when(candidatoDAO.buscarPorId(1L)).thenReturn(Optional.of(c1));
        when(cuestionarioDAO.buscarActivoPorCandidato(1L)).thenReturn(Optional.of(q));

        ValidacionCandidatosResponse res = gestor.validarCandidatos(List.of(1L));

        assertFalse(res.validos());
        assertEquals(1, res.candidatosConCuestionarioActivo().size());
        assertEquals("EN_PROCESO", res.candidatosConCuestionarioActivo().get(0).estadoCuestionario());
        assertTrue(res.mensaje().contains("PEREZ, JUAN"));
    }

    @Test
    void validarCandidatos_listaVaciaONoExiste_lanzaExcepcion() {
        assertThrows(BusinessException.class, () -> gestor.validarCandidatos(List.of()));
        when(candidatoDAO.buscarPorId(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> gestor.validarCandidatos(List.of(99L)));
    }

    @Test
    void validarCompetencias_todasEvaluables_devuelveTrue() {
        Perfil perfil = crearPerfilConCompetencia(1L, 10L, "INGENIERIA DE SOFTWARE", 7.0);
        Factor f1 = crearFactor(100L, 10L, "ARQUITECTURA");

        when(perfilDAO.buscarPorId(1L)).thenReturn(Optional.of(perfil));
        when(configuracionDAO.buscarPorParametro(GestorEvaluacion.PARAM_PREGUNTAS_POR_FACTOR))
                .thenReturn(Optional.of(crearConfig(GestorEvaluacion.PARAM_PREGUNTAS_POR_FACTOR, "2")));
        when(factorDAO.buscarActivosPorCompetencia(10L)).thenReturn(List.of(f1));
        when(cuestionarioDAO.buscarPreguntasActivasPorFactor(100L))
                .thenReturn(List.of(new Pregunta(), new Pregunta()));

        ValidacionCompetenciasResponse res = gestor.validarCompetencias(1L);

        assertTrue(res.evaluable());
        assertTrue(res.competenciasNoEvaluables().isEmpty());
        assertEquals(1, res.competenciasRequeridas().size());
    }

    @Test
    void validarCompetencias_menosDeDosPreguntas_informaNoEvaluables() {
        Perfil perfil = crearPerfilConCompetencia(1L, 10L, "GESTION DE PROYECTOS", 6.0);
        Factor f1 = crearFactor(100L, 10L, "ALCANCE");

        when(perfilDAO.buscarPorId(1L)).thenReturn(Optional.of(perfil));
        when(configuracionDAO.buscarPorParametro(GestorEvaluacion.PARAM_PREGUNTAS_POR_FACTOR))
                .thenReturn(Optional.empty());
        when(factorDAO.buscarActivosPorCompetencia(10L)).thenReturn(List.of(f1));
        when(cuestionarioDAO.buscarPreguntasActivasPorFactor(100L)).thenReturn(List.of(new Pregunta()));

        ValidacionCompetenciasResponse res = gestor.validarCompetencias(1L);

        assertFalse(res.evaluable());
        assertEquals(List.of("GESTION DE PROYECTOS"), res.competenciasNoEvaluables());
    }

    @Test
    void validarCompetencias_perfilInexistenteOSinCompetencias_lanzaExcepcion() {
        when(perfilDAO.buscarPorId(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> gestor.validarCompetencias(99L));

        Perfil vacio = new Perfil();
        vacio.setId(2L);
        vacio.setActivo(true);
        vacio.setCompetenciasRequeridas(List.of());
        when(perfilDAO.buscarPorId(2L)).thenReturn(Optional.of(vacio));
        assertThrows(BusinessException.class, () -> gestor.validarCompetencias(2L));
    }

    @Test
    void iniciarEvaluacion_caminoFeliz_creaEvaluacionYCuestionariosConClavesDe8Caracteres() {
        Candidato c1 = crearCandidato(3L, "1003", "RODRIGUEZ", "LUCAS", "40333444");
        Candidato c2 = crearCandidato(4L, "1004", "FERNANDEZ", "SOFIA", "41444555");
        Perfil perfil = crearPerfilConCompetencia(1L, 10L, "INGENIERIA DE SOFTWARE", 7.0);
        Factor f1 = crearFactor(100L, 10L, "ARQUITECTURA");

        when(candidatoDAO.buscarPorId(3L)).thenReturn(Optional.of(c1));
        when(candidatoDAO.buscarPorId(4L)).thenReturn(Optional.of(c2));
        when(cuestionarioDAO.buscarActivoPorCandidato(3L)).thenReturn(Optional.empty());
        when(cuestionarioDAO.buscarActivoPorCandidato(4L)).thenReturn(Optional.empty());
        when(perfilDAO.buscarPorId(1L)).thenReturn(Optional.of(perfil));
        when(factorDAO.buscarActivosPorCompetencia(10L)).thenReturn(List.of(f1));
        when(cuestionarioDAO.buscarPreguntasActivasPorFactor(100L))
                .thenReturn(List.of(new Pregunta(), new Pregunta()));
        when(configuracionDAO.buscarPorParametro(GestorEvaluacion.PARAM_PREGUNTAS_POR_FACTOR))
                .thenReturn(Optional.of(crearConfig(GestorEvaluacion.PARAM_PREGUNTAS_POR_FACTOR, "2")));
        when(configuracionDAO.buscarPorParametro(GestorEvaluacion.PARAM_PREGUNTAS_POR_BLOQUE))
                .thenReturn(Optional.of(crearConfig(GestorEvaluacion.PARAM_PREGUNTAS_POR_BLOQUE, "3")));
        when(configuracionDAO.buscarPorParametro(GestorEvaluacion.PARAM_TIEMPO_MAXIMO))
                .thenReturn(Optional.of(crearConfig(GestorEvaluacion.PARAM_TIEMPO_MAXIMO, "45")));

        when(evaluacionDAO.insertar(any(Evaluacion.class))).thenAnswer(inv -> {
            Evaluacion ev = inv.getArgument(0);
            ev.setId(50L);
            return true;
        });
        when(cuestionarioDAO.insertar(any(Cuestionario.class))).thenAnswer(inv -> {
            Cuestionario q = inv.getArgument(0);
            q.setId(q.getIdCandidato() * 10);
            return true;
        });

        EvaluacionResponse resp = gestor.iniciarEvaluacion(new CrearEvaluacionRequest(1L, 1L, List.of(3L, 4L)));

        assertEquals(50L, resp.idEvaluacion());
        assertEquals(2, resp.candidatos().size());
        assertTrue(resp.nombreArchivoSugerido().endsWith(".xls"));
        resp.candidatos().forEach(dto -> {
            assertNotNull(dto.claveIngreso());
            assertEquals(8, dto.claveIngreso().length());
            assertEquals("ACTIVO", dto.estado());
        });

        ArgumentCaptor<Cuestionario> cap = ArgumentCaptor.forClass(Cuestionario.class);
        verify(cuestionarioDAO, times(2)).insertar(cap.capture());
        assertEquals(45, cap.getAllValues().get(0).getTiempoMaximo());
        assertEquals(3, cap.getAllValues().get(0).getCantidadPreguntasPorBloque());
    }

    @Test
    void iniciarEvaluacion_candidatoBloqueado_lanzaBusinessException() {
        Candidato c1 = crearCandidato(1L, "1001", "PEREZ", "JUAN", "35111222");
        Cuestionario activo = new Cuestionario();
        activo.setEstado(EstadoCuestionario.ACTIVO);

        when(candidatoDAO.buscarPorId(1L)).thenReturn(Optional.of(c1));
        when(cuestionarioDAO.buscarActivoPorCandidato(1L)).thenReturn(Optional.of(activo));

        assertThrows(BusinessException.class,
                () -> gestor.iniciarEvaluacion(new CrearEvaluacionRequest(1L, 1L, List.of(1L))));
    }

    @Test
    void exportarClavesExcel_generaWorkbookSpreadsheetMLValido() {
        Evaluacion ev = new Evaluacion();
        ev.setId(50L);
        ev.setIdPerfil(1L);
        ev.setNroEvaluacion("EVAL-2026-050");
        ev.setFechaCreacion(LocalDateTime.of(2026, 12, 3, 15, 30));

        Perfil perfil = crearPerfilConCompetencia(1L, 10L, "INGENIERIA", 7.0);
        perfil.setNombre("Desarrollador Backend");

        Candidato c1 = crearCandidato(3L, "1003", "RODRIGUEZ", "LUCAS", "40333444");
        Cuestionario q = new Cuestionario();
        q.setId(30L);
        q.setIdCandidato(3L);
        q.setClaveIngreso("ZXCV5678");
        q.setEstado(EstadoCuestionario.ACTIVO);

        when(evaluacionDAO.buscarPorId(50L)).thenReturn(Optional.of(ev));
        when(perfilDAO.buscarPorId(1L)).thenReturn(Optional.of(perfil));
        when(cuestionarioDAO.buscarPorEvaluacion(50L)).thenReturn(List.of(q));
        when(candidatoDAO.buscarPorId(3L)).thenReturn(Optional.of(c1));

        GestorEvaluacion.ArchivoExportado archivo = gestor.exportarClavesExcel(50L);

        assertEquals("2026-12-03-15-30-Desarrollador_Backend.xls", archivo.nombreArchivo());
        String xml = new String(archivo.contenido(), StandardCharsets.UTF_8);
        assertTrue(xml.contains("<Workbook"));
        assertTrue(xml.contains("RODRIGUEZ"));
        assertTrue(xml.contains("ZXCV5678"));
    }

    private static Candidato crearCandidato(Long id, String nro, String apellido, String nombre, String doc) {
        Candidato c = new Candidato();
        c.setId(id);
        c.setNroCandidato(nro);
        c.setApellido(apellido);
        c.setNombre(nombre);
        c.setTipoDocumento(TipoDocumento.DNI);
        c.setNroDocumento(doc);
        c.setEliminado(false);
        return c;
    }

    private static Perfil crearPerfilConCompetencia(Long idPerfil, Long idComp, String nombreComp, double min) {
        Competencia comp = new Competencia();
        comp.setId(idComp);
        comp.setCodigo("COMP-" + idComp);
        comp.setNombre(nombreComp);

        CompetenciaRequerida req = new CompetenciaRequerida();
        req.setId(1L);
        req.setCompetencia(comp);
        req.setPuntajeMinimo(min);

        Perfil p = new Perfil();
        p.setId(idPerfil);
        p.setCodigo("PUE-01");
        p.setNombre("DESARROLLADOR SENIOR");
        p.setActivo(true);
        p.setEmpresa(new Empresa(1L, "TECHCORP"));
        p.setCompetenciasRequeridas(List.of(req));
        return p;
    }

    private static Factor crearFactor(Long id, Long idComp, String nombre) {
        Factor f = new Factor();
        f.setId(id);
        f.setIdCompetencia(idComp);
        f.setNombre(nombre);
        f.setActivo(true);
        return f;
    }

    private static ConfiguracionSistema crearConfig(String param, String valor) {
        ConfiguracionSistema cfg = new ConfiguracionSistema();
        cfg.setParametro(param);
        cfg.setValor(valor);
        return cfg;
    }
}
