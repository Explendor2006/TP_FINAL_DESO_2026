package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.Perfil;

import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO para acceso a datos de puestos/perfiles.
 */
public interface IPerfilDAO {

    boolean insertar(Perfil perfil);

    List<Perfil> buscarActivos();

    Optional<Perfil> buscarPorId(Long id);

    boolean existePorCodigo(String codigo);

    boolean existePorNombre(String nombre);
}
