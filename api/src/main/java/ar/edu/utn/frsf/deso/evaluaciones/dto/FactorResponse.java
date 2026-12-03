package ar.edu.utn.frsf.deso.evaluaciones.dto;

import ar.edu.utn.frsf.deso.evaluaciones.model.Factor;

/**
 * DTO de salida para factores.
 */
public record FactorResponse(
        Long id,
        Long idCompetencia,
        String codigo,
        String nombre,
        String descripcion,
        Integer orden,
        boolean activo
) {
    public static FactorResponse fromModel(Factor f) {
        return new FactorResponse(
                f.getId(),
                f.getIdCompetencia(),
                f.getCodigo(),
                f.getNombre(),
                f.getDescripcion(),
                f.getOrden(),
                f.estaActivo()
        );
    }
}
