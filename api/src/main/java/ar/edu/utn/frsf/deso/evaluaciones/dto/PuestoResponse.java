package ar.edu.utn.frsf.deso.evaluaciones.dto;

import ar.edu.utn.frsf.deso.evaluaciones.model.Perfil;

import java.util.List;

/**
 * DTO de salida para puestos/perfiles.
 */
public record PuestoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Long idEmpresa,
        String nombreEmpresa,
        boolean activo,
        List<CompetenciaRequeridaResponse> competencias
) {
    public static PuestoResponse fromModel(Perfil p) {
        return new PuestoResponse(
                p.getId(),
                p.getCodigo(),
                p.getNombre(),
                p.getDescripcion(),
                p.getEmpresa() != null ? p.getEmpresa().getId() : null,
                p.getEmpresa() != null ? p.getEmpresa().getNombre() : null,
                p.estaActivo(),
                p.getCompetenciasRequeridas().stream()
                        .map(CompetenciaRequeridaResponse::fromModel)
                        .toList()
        );
    }
}
