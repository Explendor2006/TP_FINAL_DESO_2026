package ar.edu.utn.frsf.deso.evaluaciones.dto;

/**
 * DTO de grilla con los datos del candidato y su clave de ingreso al cuestionario (CU 25).
 */
public record CandidatoClaveDTO(
        Long idCandidato,
        Long idCuestionario,
        String nroCandidato,
        String apellido,
        String nombre,
        String tipoDocumento,
        String nroDocumento,
        String claveIngreso,
        String estado
) {
}
