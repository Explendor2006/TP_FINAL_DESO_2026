package ar.edu.utn.frsf.deso.evaluaciones.dto;

import ar.edu.utn.frsf.deso.evaluaciones.model.Candidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoDocumento;

import java.time.LocalDate;

/**
 * DTO de salida para candidatos.
 */
public record CandidatoResponse(
        Long id,
        String nroCandidato,
        String apellido,
        String nombre,
        TipoDocumento tipoDocumento,
        String nroDocumento,
        LocalDate fechaNacimiento,
        String genero,
        String nacionalidad,
        String email,
        String escolaridad,
        boolean eliminado
) {
    public static CandidatoResponse fromModel(Candidato c) {
        return new CandidatoResponse(
                c.getId(),
                c.getNroCandidato(),
                c.getApellido(),
                c.getNombre(),
                c.getTipoDocumento(),
                c.getNroDocumento(),
                c.getFechaNacimiento(),
                c.getGenero(),
                c.getNacionalidad(),
                c.getEmail(),
                c.getEscolaridad(),
                c.estaEliminado()
        );
    }
}
