package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.Auditoria;

import java.util.List;
import java.util.Map;

/**
 * Contrato DAO para registros de auditoría.
 */
public interface IAuditoriaDAO {

    boolean insertar(Auditoria auditoria);

    List<Auditoria> buscarPorFiltros(Map<String, Object> filtros);
}
