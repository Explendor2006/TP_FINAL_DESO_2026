package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.Empresa;

import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO para empresas solicitantes de puestos.
 */
public interface IEmpresaDAO {

    List<Empresa> listarTodas();

    Optional<Empresa> buscarPorId(Long id);
}
