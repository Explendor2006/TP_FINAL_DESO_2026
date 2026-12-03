package ar.edu.utn.frsf.deso.evaluaciones.dto;

import ar.edu.utn.frsf.deso.evaluaciones.model.CompetenciaRequerida;

/**
 * DTO de salida para competencias requeridas de un puesto.
 */
public record CompetenciaRequeridaResponse(
        Long id,
        Long idCompetencia,
        String codigoCompetencia,
        String nombreCompetencia,
        Double puntajeMinimo
) {
    public static CompetenciaRequeridaResponse fromModel(CompetenciaRequerida req) {
        return new CompetenciaRequeridaResponse(
                req.getId(),
                req.getCompetencia().getId(),
                req.getCompetencia().getCodigo(),
                req.getCompetencia().getNombre(),
                req.getPuntajeMinimo()
        );
    }
}
