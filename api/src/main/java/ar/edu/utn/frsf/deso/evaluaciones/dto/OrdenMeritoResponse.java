package ar.edu.utn.frsf.deso.evaluaciones.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Reporte completo de Orden de Mérito emitido para un puesto y una o más evaluaciones (CU 28).
 */
public record OrdenMeritoResponse(
        Long idPerfil,
        String codigoPerfil,
        String nombrePerfil,
        String nombreEmpresa,
        LocalDateTime fechaEmision,
        String evaluacionesIncluidas,
        String criterioOrdenamiento,
        String descripcionCriterio,
        List<CandidatoOrdenMeritoDTO> ordenDeMerito,
        List<CandidatoOrdenMeritoDTO> completosSinMinimos,
        List<CandidatoOrdenMeritoDTO> otrosEstados
) {
}
