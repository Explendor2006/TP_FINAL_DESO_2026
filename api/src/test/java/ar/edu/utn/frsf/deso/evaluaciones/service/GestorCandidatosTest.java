package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.adapter.AdaptadorCSV;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICandidatoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ImportacionCandidatosResponse;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Candidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoDocumento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorCandidatosTest {

    @Mock
    private ICandidatoDAO candidatoDAO;

    private GestorCandidatos gestorCandidatos;

    @BeforeEach
    void setUp() {
        gestorCandidatos = new GestorCandidatos(candidatoDAO, new AdaptadorCSV());
    }

    @Test
    void importarCandidatos_conCreadosActualizadosYEliminados_retornaEstadisticasExactas() {
        String csv = """
                Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado
                2001;Martinez;Valentina;42555666;DNI;1999-03-25;M;Argentina;val@mail.com;Universitario;False
                1001;Perez;Juan Carlos;35111222;DNI;1990-05-14;H;Argentina;juan@mail.com;Universitario;False
                1004;Fernandez;Sofia;41444555;DNI;1998-11-03;M;Argentina;sofia@mail.com;Universitario;True
                2002;Gomez;Pedro;44111222;DNI;2001-01-01;H;Argentina;pedro@mail.com;Secundario;True
                """;

        Candidato existente1001 = crearCandidato("1001");
        Candidato existente1004 = crearCandidato("1004");

        when(candidatoDAO.buscarPorNroCandidato("2001")).thenReturn(Optional.empty());
        when(candidatoDAO.buscarPorNroCandidato("1001")).thenReturn(Optional.of(existente1001));
        when(candidatoDAO.buscarPorNroCandidato("1004")).thenReturn(Optional.of(existente1004));
        when(candidatoDAO.buscarPorNroCandidato("2002")).thenReturn(Optional.empty());

        ImportacionCandidatosResponse resp = gestorCandidatos.importarCandidatos(
                new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8))
        );

        assertEquals(1, resp.creados());
        assertEquals(1, resp.actualizados());
        assertEquals(2, resp.eliminados());
        assertEquals(4, resp.totalProcesados());
        verify(candidatoDAO, times(2)).insertar(any(Candidato.class));
        verify(candidatoDAO, times(2)).actualizar(any(Candidato.class));
    }

    @Test
    void importarCandidatos_conCsvInvalido_lanzaBusinessException() {
        String csvColumnasMal = "Nro;Apellido\n1001;Perez\n";
        assertThrows(BusinessException.class, () -> gestorCandidatos.importarCandidatos(
                new ByteArrayInputStream(csvColumnasMal.getBytes(StandardCharsets.UTF_8))));

        String csvFechaMal = """
                Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado
                2001;Martinez;Val;42555666;DNI;25-03-1999;M;Argentina;val@mail.com;Univ;False
                """;
        assertThrows(BusinessException.class, () -> gestorCandidatos.importarCandidatos(
                new ByteArrayInputStream(csvFechaMal.getBytes(StandardCharsets.UTF_8))));

        assertThrows(BusinessException.class, () -> gestorCandidatos.importarCandidatos(null));
    }

    @Test
    void listarYBuscarCandidatos_retornaCandidatosMapeados() {
        Candidato c = crearCandidato("1001");
        when(candidatoDAO.listarTodos()).thenReturn(List.of(c));
        when(candidatoDAO.buscarPorCriterios("PEREZ", null, null)).thenReturn(List.of(c));

        assertEquals(1, gestorCandidatos.listarCandidatos().size());
        assertEquals(1, gestorCandidatos.buscarCandidatos(" PEREZ ", "", null).size());
    }

    private static Candidato crearCandidato(String nro) {
        Candidato c = new Candidato();
        c.setId(1L);
        c.setNroCandidato(nro);
        c.setApellido("PEREZ");
        c.setNombre("JUAN");
        c.setTipoDocumento(TipoDocumento.DNI);
        c.setNroDocumento("35111222");
        c.setFechaNacimiento(LocalDate.of(1990, 5, 14));
        c.setGenero("H");
        c.setNacionalidad("ARGENTINA");
        c.setEmail("juan@mail.com");
        c.setEscolaridad("UNIVERSITARIO");
        c.setEliminado(false);
        return c;
    }
}
