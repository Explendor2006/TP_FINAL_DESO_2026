package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.adapter.IAutenticacionLDAP;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICandidatoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICuestionarioDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.AuthResponse;
import ar.edu.utn.frsf.deso.evaluaciones.exception.UnauthorizedException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Candidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.Consultor;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoDocumento;
import org.springframework.stereotype.Service;

/**
 * Servicio de negocio responsable del Caso de Uso 01: Autenticar Usuario.
 * Soporta autenticación de Consultores vía LDAP y de Candidatos con cuestionario vigente.
 */
@Service
public class GestorAutenticacion {

    public static final int MAX_USUARIO_LENGTH = 15;
    public static final int MAX_PASSWORD_LENGTH = 20;
    public static final String MSG_ERROR_CONSULTOR = "El usuario o la contraseña no son válidos";
    public static final String MSG_ERROR_CANDIDATO =
            "Los datos ingresados no son válidos o no existe un cuestionario para el Candidato";

    private final IAutenticacionLDAP authLDAP;
    private final ICandidatoDAO candidatoDAO;
    private final ICuestionarioDAO cuestionarioDAO;

    public GestorAutenticacion(IAutenticacionLDAP authLDAP,
                               ICandidatoDAO candidatoDAO,
                               ICuestionarioDAO cuestionarioDAO) {
        this.authLDAP = authLDAP;
        this.candidatoDAO = candidatoDAO;
        this.cuestionarioDAO = cuestionarioDAO;
    }

    /**
     * Autentica a un usuario consultor normalizando el identificador a mayúsculas y validando contra LDAP.
     *
     * @param usuario  identificador de usuario (máximo 15 caracteres)
     * @param password contraseña en texto plano (máximo 20 caracteres)
     * @return datos del consultor autenticado
     */
    public AuthResponse autenticarConsultor(String usuario, String password) {
        if (usuario == null || usuario.isBlank() || password == null || password.isBlank()) {
            throw new UnauthorizedException(MSG_ERROR_CONSULTOR);
        }
        String usuarioNormalizado = usuario.trim().toUpperCase();
        if (usuarioNormalizado.length() > MAX_USUARIO_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            throw new UnauthorizedException(MSG_ERROR_CONSULTOR);
        }

        Consultor consultor = authLDAP.autenticar(usuarioNormalizado, password)
                .orElseThrow(() -> new UnauthorizedException(MSG_ERROR_CONSULTOR));

        return AuthResponse.paraConsultor(
                consultor.getId(),
                consultor.getUsuario(),
                consultor.getNombre(),
                consultor.getApellido(),
                consultor.getArea()
        );
    }

    /**
     * Autentica a un candidato verificando su documento, existencia de cuestionario ACTIVO o EN_PROCESO
     * y coincidencia de la clave de ingreso.
     *
     * @param tipoDocumento tipo de documento (DNI, LE, LC, PP)
     * @param nroDocumento  número de documento del candidato
     * @param clave         clave aleatoria asignada al cuestionario
     * @return datos del candidato y su cuestionario vigente
     */
    public AuthResponse autenticarCandidato(TipoDocumento tipoDocumento, String nroDocumento, String clave) {
        if (tipoDocumento == null || nroDocumento == null || nroDocumento.isBlank()
                || clave == null || clave.isBlank()) {
            throw new UnauthorizedException(MSG_ERROR_CANDIDATO);
        }

        String documentoNormalizado = nroDocumento.trim();
        String claveNormalizada = clave.trim();

        Candidato candidato = candidatoDAO.buscarPorDocumento(tipoDocumento, documentoNormalizado)
                .filter(c -> !c.estaEliminado())
                .orElseThrow(() -> new UnauthorizedException(MSG_ERROR_CANDIDATO));

        Cuestionario cuestionario = cuestionarioDAO.buscarActivoPorCandidato(candidato.getId())
                .filter(Cuestionario::estaVigenteParaIngreso)
                .filter(q -> claveNormalizada.equals(q.getClaveIngreso()))
                .orElseThrow(() -> new UnauthorizedException(MSG_ERROR_CANDIDATO));

        return AuthResponse.paraCandidato(
                candidato.getId(),
                candidato.getDocumento(),
                candidato.getNombre(),
                candidato.getApellido(),
                cuestionario.getEstado().name(),
                cuestionario.getId()
        );
    }
}
