package ar.edu.utn.frsf.deso.evaluaciones.dto;

import java.util.List;

/**
 * Resultado de la validación de candidatos seleccionados en CU 25.
 */
public record ValidacionCandidatosResponse(
        boolean validos,
        String mensaje,
        List<CandidatoBloqueadoDTO> candidatosConCuestionarioActivo
) {
    /**
     * Detalle de un candidato que ya posee un cuestionario ACTIVO o EN_PROCESO.
     */
    public record CandidatoBloqueadoDTO(
            Long idCandidato,
            String nroCandidato,
            String apellido,
            String nombre,
            String tipoDocumento,
            String nroDocumento,
            String estadoCuestionario
    ) {
    }
}
