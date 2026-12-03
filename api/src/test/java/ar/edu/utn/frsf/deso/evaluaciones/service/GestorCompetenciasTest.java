package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.dao.ICompetenciaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IFactorDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaCompetenciaRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaFactorRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.CompetenciaResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.FactorResponse;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.exception.ResourceNotFoundException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Competencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.Factor;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorCompetenciasTest {

    @Mock
    private ICompetenciaDAO competenciaDAO;

    @Mock
    private IFactorDAO factorDAO;

    @InjectMocks
    private GestorCompetencias gestorCompetencias;

    @Test
    void altaCompetencia_conDatosValidos_normalizaAMayusculasEInserta() {
        AltaCompetenciaRequest req = new AltaCompetenciaRequest(
                " comp-cloud ", " arquitectura cloud ", " diseno distribuido ", TipoCompetencia.TECNICA
        );
        when(competenciaDAO.existePorCodigo("COMP-CLOUD")).thenReturn(false);
        when(competenciaDAO.existePorNombre("ARQUITECTURA CLOUD")).thenReturn(false);
        doAnswer(inv -> {
            Competencia c = inv.getArgument(0);
            c.setId(10L);
            return true;
        }).when(competenciaDAO).insertar(any(Competencia.class));

        CompetenciaResponse resp = gestorCompetencias.altaCompetencia(req);

        assertEquals(10L, resp.id());
        assertEquals("COMP-CLOUD", resp.codigo());
        assertEquals("ARQUITECTURA CLOUD", resp.nombre());
        assertEquals("DISENO DISTRIBUIDO", resp.descripcion());
        assertTrue(resp.activo());
    }

    @Test
    void altaCompetencia_conDatosFaltantesOCodigoONombreExistente_lanzaBusinessException() {
        assertThrows(BusinessException.class, () -> gestorCompetencias.altaCompetencia(null));
        assertThrows(BusinessException.class, () -> gestorCompetencias.altaCompetencia(
                new AltaCompetenciaRequest("", "NOMBRE", "DESC", TipoCompetencia.TECNICA)));

        when(competenciaDAO.existePorCodigo("COMP-1")).thenReturn(true);
        assertThrows(BusinessException.class, () -> gestorCompetencias.altaCompetencia(
                new AltaCompetenciaRequest("comp-1", "NOMBRE", "DESC", TipoCompetencia.TECNICA)));

        when(competenciaDAO.existePorCodigo("COMP-2")).thenReturn(false);
        when(competenciaDAO.existePorNombre("YA EXISTE")).thenReturn(true);
        assertThrows(BusinessException.class, () -> gestorCompetencias.altaCompetencia(
                new AltaCompetenciaRequest("comp-2", "ya existe", "DESC", TipoCompetencia.ACTITUDINAL)));
    }

    @Test
    void buscarCompetencias_conYSinFiltro_delegaCorrectamente() {
        Competencia c = crearCompetencia(1L, "COMP-GP", "GESTION DE PROYECTOS");
        when(competenciaDAO.buscarActivas()).thenReturn(List.of(c));
        when(competenciaDAO.buscarPorNombre("GESTION")).thenReturn(List.of(c));

        assertEquals(1, gestorCompetencias.buscarCompetencias(null).size());
        assertEquals(1, gestorCompetencias.buscarCompetencias("  GESTION ").size());
        verify(competenciaDAO).buscarActivas();
        verify(competenciaDAO).buscarPorNombre("GESTION");
    }

    @Test
    void altaFactor_conDatosValidos_normalizaEInserta() {
        Competencia comp = crearCompetencia(1L, "COMP-GP", "GESTION DE PROYECTOS");
        when(competenciaDAO.buscarPorId(1L)).thenReturn(Optional.of(comp));
        when(factorDAO.existePorCodigo("FAC-RIE")).thenReturn(false);
        when(factorDAO.existePorNombre("GESTION DE RIESGOS")).thenReturn(false);
        when(factorDAO.existeOrden(1L, 3)).thenReturn(false);
        doAnswer(inv -> {
            Factor f = inv.getArgument(0);
            f.setId(20L);
            return true;
        }).when(factorDAO).insertar(any(Factor.class));

        FactorResponse resp = gestorCompetencias.altaFactor(
                new AltaFactorRequest(1L, " fac-rie ", " gestion de riesgos ", " analisis de riesgos ", 3)
        );

        assertEquals(20L, resp.id());
        assertEquals(1L, resp.idCompetencia());
        assertEquals("FAC-RIE", resp.codigo());
        assertEquals("GESTION DE RIESGOS", resp.nombre());
        assertEquals(3, resp.orden());
    }

    @Test
    void altaFactor_cuandoFaltanDatosONoExisteCompetenciaOOrdenDuplicado_lanzaExcepcion() {
        assertThrows(BusinessException.class, () -> gestorCompetencias.altaFactor(null));
        assertThrows(BusinessException.class, () -> gestorCompetencias.altaFactor(
                new AltaFactorRequest(1L, "FAC", "NOM", "DESC", 0)));

        when(competenciaDAO.buscarPorId(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> gestorCompetencias.altaFactor(
                new AltaFactorRequest(99L, "FAC", "NOM", "DESC", 1)));

        Competencia comp = crearCompetencia(1L, "COMP-GP", "GESTION");
        when(competenciaDAO.buscarPorId(1L)).thenReturn(Optional.of(comp));

        when(factorDAO.existePorCodigo("FAC-1")).thenReturn(true);
        assertThrows(BusinessException.class, () -> gestorCompetencias.altaFactor(
                new AltaFactorRequest(1L, "FAC-1", "NOM", "DESC", 1)));

        when(factorDAO.existePorCodigo("FAC-2")).thenReturn(false);
        when(factorDAO.existePorNombre("NOM-DUP")).thenReturn(true);
        assertThrows(BusinessException.class, () -> gestorCompetencias.altaFactor(
                new AltaFactorRequest(1L, "FAC-2", "NOM-DUP", "DESC", 1)));

        when(factorDAO.existePorNombre("NOM-OK")).thenReturn(false);
        when(factorDAO.existeOrden(1L, 1)).thenReturn(true);
        assertThrows(BusinessException.class, () -> gestorCompetencias.altaFactor(
                new AltaFactorRequest(1L, "FAC-2", "NOM-OK", "DESC", 1)));
    }

    @Test
    void listarYBuscarFactores_retornaResultadosMapeados() {
        Factor f = new Factor();
        f.setId(5L);
        f.setIdCompetencia(1L);
        f.setCodigo("FAC-ALC");
        f.setNombre("ALCANCE");
        f.setDescripcion("DESC");
        f.setOrden(1);
        f.setActivo(true);

        when(factorDAO.buscarActivosPorCompetencia(1L)).thenReturn(List.of(f));
        when(factorDAO.buscarPorFiltros("GESTION", null)).thenReturn(List.of(f));

        assertEquals(1, gestorCompetencias.obtenerFactoresPorCompetencia(1L).size());
        assertEquals(1, gestorCompetencias.buscarFactores(" GESTION ", " ").size());
    }

    private static Competencia crearCompetencia(Long id, String codigo, String nombre) {
        Competencia c = new Competencia();
        c.setId(id);
        c.setCodigo(codigo);
        c.setNombre(nombre);
        c.setDescripcion("DESC");
        c.setTipo(TipoCompetencia.TECNICA);
        c.setActivo(true);
        return c;
    }
}
