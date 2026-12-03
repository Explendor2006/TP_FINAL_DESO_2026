package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.Evaluacion;

import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO para acceso a datos de evaluaciones.
 */
public interface IEvaluacionDAO {

    boolean insertar(Evaluacion evaluacion);

    Optional<Evaluacion> buscarPorId(Long id);

    List<Evaluacion> buscarPorPerfil(Long idPerfil);
}
