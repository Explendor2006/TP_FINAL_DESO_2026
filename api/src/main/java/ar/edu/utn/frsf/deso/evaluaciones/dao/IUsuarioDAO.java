package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.Consultor;

import java.util.Optional;

/**
 * Contrato DAO para acceso a datos de usuarios y consultores.
 */
public interface IUsuarioDAO {

    /**
     * Busca un consultor activo por su nombre de usuario (normalizado en mayúsculas).
     */
    Optional<Consultor> buscarConsultorPorUsuario(String nombreUsuario);
}
