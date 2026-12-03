package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.ConfiguracionSistema;

import java.util.Optional;

/**
 * Contrato DAO para parámetros de configuración del sistema.
 */
public interface IConfiguracionSistemaDAO {

    Optional<ConfiguracionSistema> buscarPorParametro(String parametro);
}
