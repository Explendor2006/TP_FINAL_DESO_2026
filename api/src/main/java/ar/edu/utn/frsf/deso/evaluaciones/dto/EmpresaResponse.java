package ar.edu.utn.frsf.deso.evaluaciones.dto;

import ar.edu.utn.frsf.deso.evaluaciones.model.Empresa;

/**
 * DTO de salida para empresas.
 */
public record EmpresaResponse(
        Long id,
        String nombre
) {
    public static EmpresaResponse fromModel(Empresa e) {
        return new EmpresaResponse(e.getId(), e.getNombre());
    }
}
