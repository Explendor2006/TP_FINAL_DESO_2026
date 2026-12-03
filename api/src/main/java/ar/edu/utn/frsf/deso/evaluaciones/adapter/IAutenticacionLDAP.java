package ar.edu.utn.frsf.deso.evaluaciones.adapter;

import ar.edu.utn.frsf.deso.evaluaciones.model.Consultor;

import java.util.Optional;

/**
 * Interfaz objetivo del patrón Adapter para validar credenciales contra el servicio LDAP corporativo.
 */
public interface IAutenticacionLDAP {

    Optional<Consultor> autenticar(String usuario, String password);
}
