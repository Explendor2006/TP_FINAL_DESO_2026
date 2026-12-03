package ar.edu.utn.frsf.deso.evaluaciones.dto;

/**
 * Respuesta de autenticación exitosa (CU 01) indicando el perfil autenticado y datos básicos de sesión.
 */
public record AuthResponse(
        String rol,
        Long usuarioId,
        String identificador,
        String nombre,
        String apellido,
        String detalle,
        Long idCuestionario
) {
    public static AuthResponse paraConsultor(Long id, String usuario, String nombre, String apellido, String area) {
        return new AuthResponse("CONSULTOR", id, usuario, nombre, apellido, area, null);
    }

    public static AuthResponse paraCandidato(Long idCandidato, String documento, String nombre, String apellido,
                                             String estadoCuestionario, Long idCuestionario) {
        return new AuthResponse("CANDIDATO", idCandidato, documento, nombre, apellido, estadoCuestionario, idCuestionario);
    }
}
