package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.Factor;

import java.util.List;

/**
 * Contrato DAO para acceso a datos de factores.
 */
public interface IFactorDAO {

    boolean insertar(Factor factor);

    boolean actualizar(Factor factor);

    List<Factor> buscarPorFiltros(String nombreCompetencia, String nombreFactor);

    List<Factor> buscarActivosPorCompetencia(Long idCompetencia);

    boolean existeOrden(Long idCompetencia, Integer orden);

    boolean existePorCodigo(String codigo);

    boolean existePorNombre(String nombre);
}
