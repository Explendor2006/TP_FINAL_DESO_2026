package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.Competencia;

import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO para acceso a datos de competencias.
 */
public interface ICompetenciaDAO {

    boolean insertar(Competencia competencia);

    boolean actualizar(Competencia competencia);

    List<Competencia> buscarPorNombre(String nombre);

    List<Competencia> buscarActivas();

    Optional<Competencia> buscarPorId(Long id);

    boolean existePorCodigo(String codigo);

    boolean existePorNombre(String nombre);
}
