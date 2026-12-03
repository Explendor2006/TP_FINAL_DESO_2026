package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.adapter.IAutenticacionLDAP;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICandidatoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICuestionarioDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.AuthResponse;
import ar.edu.utn.frsf.deso.evaluaciones.exception.UnauthorizedException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Candidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.Consultor;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoDocumento;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GestorAutenticacionTest {

    @Mock
    private IAutenticacionLDAP authLDAP;

    @Mock
    private ICandidatoDAO candidatoDAO;

    @Mock
    private ICuestionarioDAO cuestionarioDAO;

    @InjectMocks
    private GestorAutenticacion gestorAutenticacion;

    @Test
    void autenticarConsultor_conCredencialesValidasYMinusculas_normalizaYRetornaConsultor() {
        Consultor consultor = new Consultor(
                1L, "ADMIN", "FABRICIO", "MANGIONI",
                "fmangioni@capitalhumano.com.ar", true, "LEG-1001", "SELECCION IT"
        );
        when(authLDAP.autenticar("ADMIN", "admin123")).thenReturn(Optional.of(consultor));

        AuthResponse response = gestorAutenticacion.autenticarConsultor("  admin ", "admin123");

        assertEquals("CONSULTOR", response.rol());
        assertEquals(1L, response.usuarioId());
        assertEquals("ADMIN", response.identificador());
        assertEquals("FABRICIO", response.nombre());
        assertEquals("MANGIONI", response.apellido());
        assertEquals("SELECCION IT", response.detalle());
        assertNull(response.idCuestionario());
        verify(authLDAP).autenticar("ADMIN", "admin123");
    }

    @Test
    void autenticarConsultor_conCredencialesInvalidas_lanzaUnauthorized() {
        when(authLDAP.autenticar("ADMIN", "wrong")).thenReturn(Optional.empty());

        UnauthorizedException ex = assertThrows(
                UnauthorizedException.class,
                () -> gestorAutenticacion.autenticarConsultor("admin", "wrong")
        );

        assertEquals(GestorAutenticacion.MSG_ERROR_CONSULTOR, ex.getMessage());
    }

    @Test
    void autenticarConsultor_conCamposVaciosOExcedidos_lanzaUnauthorizedSinLlamarLDAP() {
        assertThrows(UnauthorizedException.class, () -> gestorAutenticacion.autenticarConsultor(" ", "admin123"));
        assertThrows(UnauthorizedException.class, () -> gestorAutenticacion.autenticarConsultor("ADMIN", ""));
        assertThrows(UnauthorizedException.class,
                () -> gestorAutenticacion.autenticarConsultor("USUARIO_DEMASIADO_LARGO", "admin123"));
        assertThrows(UnauthorizedException.class,
                () -> gestorAutenticacion.autenticarConsultor("ADMIN", "123456789012345678901"));

        verifyNoInteractions(authLDAP);
    }

    @Test
    void autenticarCandidato_conCuestionarioActivoYClaveCorrecta_retornaCandidato() {
        Candidato candidato = crearCandidato(10L, false);
        Cuestionario cuestionario = crearCuestionario(50L, 10L, EstadoCuestionario.ACTIVO, "AB12CD34");

        when(candidatoDAO.buscarPorDocumento(TipoDocumento.DNI, "35111222")).thenReturn(Optional.of(candidato));
        when(cuestionarioDAO.buscarActivoPorCandidato(10L)).thenReturn(Optional.of(cuestionario));

        AuthResponse response = gestorAutenticacion.autenticarCandidato(TipoDocumento.DNI, " 35111222 ", "AB12CD34");

        assertEquals("CANDIDATO", response.rol());
        assertEquals(10L, response.usuarioId());
        assertEquals("DNI 35111222", response.identificador());
        assertEquals("ACTIVO", response.detalle());
        assertEquals(50L, response.idCuestionario());
    }

    @Test
    void autenticarCandidato_conCuestionarioEnProcesoYClaveCorrecta_retornaCandidato() {
        Candidato candidato = crearCandidato(10L, false);
        Cuestionario cuestionario = crearCuestionario(51L, 10L, EstadoCuestionario.EN_PROCESO, "AB12CD34");

        when(candidatoDAO.buscarPorDocumento(TipoDocumento.DNI, "35111222")).thenReturn(Optional.of(candidato));
        when(cuestionarioDAO.buscarActivoPorCandidato(10L)).thenReturn(Optional.of(cuestionario));

        AuthResponse response = gestorAutenticacion.autenticarCandidato(TipoDocumento.DNI, "35111222", "AB12CD34");

        assertEquals("EN_PROCESO", response.detalle());
        assertEquals(51L, response.idCuestionario());
    }

    @Test
    void autenticarCandidato_conClaveIncorrectaOCuestionarioNoVigente_lanzaUnauthorized() {
        Candidato candidato = crearCandidato(10L, false);
        Cuestionario cuestionario = crearCuestionario(50L, 10L, EstadoCuestionario.COMPLETO, "AB12CD34");

        when(candidatoDAO.buscarPorDocumento(TipoDocumento.DNI, "35111222")).thenReturn(Optional.of(candidato));
        when(cuestionarioDAO.buscarActivoPorCandidato(10L)).thenReturn(Optional.of(cuestionario));

        UnauthorizedException exEstado = assertThrows(
                UnauthorizedException.class,
                () -> gestorAutenticacion.autenticarCandidato(TipoDocumento.DNI, "35111222", "AB12CD34")
        );
        assertEquals(GestorAutenticacion.MSG_ERROR_CANDIDATO, exEstado.getMessage());

        cuestionario.setEstado(EstadoCuestionario.ACTIVO);
        UnauthorizedException exClave = assertThrows(
                UnauthorizedException.class,
                () -> gestorAutenticacion.autenticarCandidato(TipoDocumento.DNI, "35111222", "CLAVE_MAL")
        );
        assertEquals(GestorAutenticacion.MSG_ERROR_CANDIDATO, exClave.getMessage());
    }

    @Test
    void autenticarCandidato_cuandoNoExisteOEliminadoOParametrosInvalidos_lanzaUnauthorized() {
        assertThrows(UnauthorizedException.class,
                () -> gestorAutenticacion.autenticarCandidato(null, "35111222", "AB12CD34"));
        assertThrows(UnauthorizedException.class,
                () -> gestorAutenticacion.autenticarCandidato(TipoDocumento.DNI, "", "AB12CD34"));
        assertThrows(UnauthorizedException.class,
                () -> gestorAutenticacion.autenticarCandidato(TipoDocumento.DNI, "35111222", " "));

        when(candidatoDAO.buscarPorDocumento(TipoDocumento.DNI, "99999999")).thenReturn(Optional.empty());
        assertThrows(UnauthorizedException.class,
                () -> gestorAutenticacion.autenticarCandidato(TipoDocumento.DNI, "99999999", "AB12CD34"));

        Candidato eliminado = crearCandidato(11L, true);
        when(candidatoDAO.buscarPorDocumento(TipoDocumento.DNI, "30999888")).thenReturn(Optional.of(eliminado));
        assertThrows(UnauthorizedException.class,
                () -> gestorAutenticacion.autenticarCandidato(TipoDocumento.DNI, "30999888", "AB12CD34"));
    }

    private Candidato crearCandidato(Long id, boolean eliminado) {
        Candidato c = new Candidato();
        c.setId(id);
        c.setNroCandidato("1001");
        c.setNombre("JUAN");
        c.setApellido("PEREZ");
        c.setTipoDocumento(TipoDocumento.DNI);
        c.setNroDocumento("35111222");
        c.setEliminado(eliminado);
        return c;
    }

    private Cuestionario crearCuestionario(Long id, Long idCandidato, EstadoCuestionario estado, String clave) {
        Cuestionario q = new Cuestionario();
        q.setId(id);
        q.setIdCandidato(idCandidato);
        q.setEstado(estado);
        q.setClaveIngreso(clave);
        return q;
    }
}
