package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.dao.ICompetenciaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IEmpresaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IPerfilDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaPuestoRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.CompetenciaRequeridaRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.PuestoResponse;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.exception.ResourceNotFoundException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Competencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.Empresa;
import ar.edu.utn.frsf.deso.evaluaciones.model.Perfil;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoCompetencia;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorPuestosTest {

    @Mock
    private IPerfilDAO perfilDAO;

    @Mock
    private IEmpresaDAO empresaDAO;

    @Mock
    private ICompetenciaDAO competenciaDAO;

    @InjectMocks
    private GestorPuestos gestorPuestos;

    @Test
    void altaPuesto_conDatosValidos_normalizaYPersistePerfilConCompetencias() {
        Empresa emp = new Empresa(1L, "TECHCORP ARGENTINA");
        Competencia comp = crearCompetencia(2L, "COMP-ING", "INGENIERIA DE SOFTWARE", true);

        when(perfilDAO.existePorCodigo("PUE-QA-SR")).thenReturn(false);
        when(perfilDAO.existePorNombre("QA AUTOMATION SENIOR")).thenReturn(false);
        when(empresaDAO.buscarPorId(1L)).thenReturn(Optional.of(emp));
        when(competenciaDAO.buscarPorId(2L)).thenReturn(Optional.of(comp));
        doAnswer(inv -> {
            Perfil p = inv.getArgument(0);
            p.setId(99L);
            return true;
        }).when(perfilDAO).insertar(any(Perfil.class));

        AltaPuestoRequest req = new AltaPuestoRequest(
                " pue-qa-sr ",
                " qa automation senior ",
                " automatizacion de pruebas ",
                1L,
                List.of(new CompetenciaRequeridaRequest(2L, 8.5))
        );

        PuestoResponse resp = gestorPuestos.altaPuesto(req);

        assertEquals(99L, resp.id());
        assertEquals("PUE-QA-SR", resp.codigo());
        assertEquals("QA AUTOMATION SENIOR", resp.nombre());
        assertEquals("TECHCORP ARGENTINA", resp.nombreEmpresa());
        assertEquals(1, resp.competencias().size());
        assertEquals(8.5, resp.competencias().get(0).puntajeMinimo());
        assertTrue(resp.activo());
    }

    @Test
    void altaPuesto_conDatosFaltantesODuplicados_lanzaBusinessException() {
        assertThrows(BusinessException.class, () -> gestorPuestos.altaPuesto(null));
        assertThrows(BusinessException.class, () -> gestorPuestos.altaPuesto(
                new AltaPuestoRequest("COD", "NOM", "DESC", 1L, List.of())));

        when(perfilDAO.existePorCodigo("COD-1")).thenReturn(true);
        assertThrows(BusinessException.class, () -> gestorPuestos.altaPuesto(
                new AltaPuestoRequest("cod-1", "NOM", "DESC", 1L,
                        List.of(new CompetenciaRequeridaRequest(1L, 5.0)))));

        when(perfilDAO.existePorCodigo("COD-2")).thenReturn(false);
        when(perfilDAO.existePorNombre("NOM-DUP")).thenReturn(true);
        assertThrows(BusinessException.class, () -> gestorPuestos.altaPuesto(
                new AltaPuestoRequest("cod-2", "nom-dup", "DESC", 1L,
                        List.of(new CompetenciaRequeridaRequest(1L, 5.0)))));
    }

    @Test
    void altaPuesto_cuandoEmpresaOCompetenciaNoExisteORepetidaOPonderacionInvalida_lanzaExcepcion() {
        when(perfilDAO.existePorCodigo("COD-3")).thenReturn(false);
        when(perfilDAO.existePorNombre("NOM-3")).thenReturn(false);

        when(empresaDAO.buscarPorId(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> gestorPuestos.altaPuesto(
                new AltaPuestoRequest("COD-3", "NOM-3", "DESC", 999L,
                        List.of(new CompetenciaRequeridaRequest(1L, 5.0)))));

        when(empresaDAO.buscarPorId(1L)).thenReturn(Optional.of(new Empresa(1L, "EMP")));
        when(competenciaDAO.buscarPorId(2L)).thenReturn(Optional.of(crearCompetencia(2L, "C2", "N2", true)));

        assertThrows(BusinessException.class, () -> gestorPuestos.altaPuesto(
                new AltaPuestoRequest("COD-3", "NOM-3", "DESC", 1L,
                        List.of(
                                new CompetenciaRequeridaRequest(2L, 5.0),
                                new CompetenciaRequeridaRequest(2L, 7.0)
                        ))));

        assertThrows(BusinessException.class, () -> gestorPuestos.altaPuesto(
                new AltaPuestoRequest("COD-3", "NOM-3", "DESC", 1L,
                        List.of(new CompetenciaRequeridaRequest(2L, 11.0)))));

        when(competenciaDAO.buscarPorId(77L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> gestorPuestos.altaPuesto(
                new AltaPuestoRequest("COD-3", "NOM-3", "DESC", 1L,
                        List.of(new CompetenciaRequeridaRequest(77L, 5.0)))));
    }

    @Test
    void listarEmpresasYPuestosActivos_retornaListasMapeadas() {
        Empresa emp = new Empresa(1L, "TECHCORP");
        Perfil perfil = new Perfil();
        perfil.setId(1L);
        perfil.setCodigo("PUE-1");
        perfil.setNombre("DEV");
        perfil.setDescripcion("DESC");
        perfil.setEmpresa(emp);
        perfil.setActivo(true);

        when(empresaDAO.listarTodas()).thenReturn(List.of(emp));
        when(perfilDAO.buscarActivos()).thenReturn(List.of(perfil));

        assertEquals(1, gestorPuestos.listarEmpresas().size());
        assertEquals(1, gestorPuestos.listarPuestosActivos().size());
    }

    private static Competencia crearCompetencia(Long id, String codigo, String nombre, boolean activa) {
        Competencia c = new Competencia();
        c.setId(id);
        c.setCodigo(codigo);
        c.setNombre(nombre);
        c.setTipo(TipoCompetencia.TECNICA);
        c.setActivo(activa);
        return c;
    }
}
