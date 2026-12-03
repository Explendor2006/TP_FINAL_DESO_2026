package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.Candidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoDocumento;

import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO para acceso a datos de candidatos.
 */
public interface ICandidatoDAO {

    boolean insertar(Candidato candidato);

    boolean actualizar(Candidato candidato);

    Optional<Candidato> buscarPorId(Long id);

    Optional<Candidato> buscarPorDocumento(TipoDocumento tipoDocumento, String nroDocumento);

    Optional<Candidato> buscarPorNroCandidato(String nroCandidato);

    List<Candidato> buscarPorCriterios(String apellido, String nombre, String nroCandidato);

    List<Candidato> listarTodos();
}
