package ar.edu.utn.frsf.deso.evaluaciones.dto;

import ar.edu.utn.frsf.deso.evaluaciones.model.Competencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoCompetencia;

/**
 * DTO de salida para competencias.
 */
public record CompetenciaResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        TipoCompetencia tipo,
        boolean activo
) {
    public static CompetenciaResponse fromModel(Competencia c) {
        return new CompetenciaResponse(
                c.getId(),
                c.getCodigo(),
                c.getNombre(),
                c.getDescripcion(),
                c.getTipo(),
                c.estaActivo()
        );
    }
}
