package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.GrupoOpcionRespuesta;

import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO para plantillas reutilizables de opciones de respuesta (CU 24 y CU 29).
 */
public interface IGrupoOpcionRespuestaDAO {

    boolean insertar(GrupoOpcionRespuesta grupo);

    boolean actualizar(GrupoOpcionRespuesta grupo);

    List<GrupoOpcionRespuesta> buscarPorNombre(String nombre);

    Optional<GrupoOpcionRespuesta> buscarPorId(Long id);

    boolean existePorNombre(String nombre);
}
