package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.Resultado;

import java.util.Optional;

/**
 * Contrato DAO para acceso a datos de resultados de cuestionarios,
 * incluyendo el detalle por competencia y por factor.
 */
public interface IResultadoDAO {

    /**
     * Persiste un resultado consolidado junto con sus resultados por competencia y por factor.
     *
     * @param resultado resultado calculado del cuestionario
     * @return {@code true} si la inserción fue exitosa
     */
    boolean insertar(Resultado resultado);

    /**
     * Busca el resultado consolidado correspondiente a un cuestionario.
     *
     * @param idCuestionario identificador del cuestionario
     * @return resultado con competencias y factores cargados, si existe
     */
    Optional<Resultado> buscarPorCuestionario(Long idCuestionario);
}
