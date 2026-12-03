package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;

import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO para acceso a datos de cuestionarios.
 */
public interface ICuestionarioDAO {

    boolean insertar(Cuestionario cuestionario);

    boolean actualizar(Cuestionario cuestionario);

    Optional<Cuestionario> buscarActivoPorCandidato(Long idCandidato);

    List<Cuestionario> buscarPorEvaluacion(Long idEvaluacion);
}
