package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.dao.ICompetenciaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IFactorDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaCompetenciaRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaFactorRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.CompetenciaResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.FactorResponse;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.exception.ResourceNotFoundException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Competencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.Factor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de negocio para la gestión de Competencias (CU 13) y Factores (CU 17).
 */
@Service
public class GestorCompetencias {

    private final ICompetenciaDAO competenciaDAO;
    private final IFactorDAO factorDAO;

    public GestorCompetencias(ICompetenciaDAO competenciaDAO, IFactorDAO factorDAO) {
        this.competenciaDAO = competenciaDAO;
        this.factorDAO = factorDAO;
    }

    /**
     * Da de alta una nueva competencia validando obligatoriedad y unicidad de código y nombre (CU 13).
     */
    @Transactional
    public CompetenciaResponse altaCompetencia(AltaCompetenciaRequest request) {
        if (request == null || isBlank(request.codigo()) || isBlank(request.nombre())
                || isBlank(request.descripcion()) || request.tipo() == null) {
            throw new BusinessException("Todos los datos de la competencia son obligatorios");
        }

        String codigo = request.codigo().trim().toUpperCase();
        String nombre = request.nombre().trim().toUpperCase();
        String descripcion = request.descripcion().trim().toUpperCase();

        if (competenciaDAO.existePorCodigo(codigo)) {
            throw new BusinessException("Ya existe una competencia con el código " + codigo);
        }
        if (competenciaDAO.existePorNombre(nombre)) {
            throw new BusinessException("Ya existe una competencia con el nombre " + nombre);
        }

        Competencia competencia = new Competencia();
        competencia.setCodigo(codigo);
        competencia.setNombre(nombre);
        competencia.setDescripcion(descripcion);
        competencia.setTipo(request.tipo());
        competencia.setActivo(true);

        competenciaDAO.insertar(competencia);
        return CompetenciaResponse.fromModel(competencia);
    }

    public List<CompetenciaResponse> buscarCompetencias(String nombre) {
        List<Competencia> competencias = isBlank(nombre)
                ? competenciaDAO.buscarActivas()
                : competenciaDAO.buscarPorNombre(nombre.trim());
        return competencias.stream()
                .map(CompetenciaResponse::fromModel)
                .toList();
    }

    /**
     * Da de alta un nuevo factor dentro de una competencia existente validando unicidad y orden (CU 17).
     */
    @Transactional
    public FactorResponse altaFactor(AltaFactorRequest request) {
        if (request == null || request.idCompetencia() == null || isBlank(request.codigo())
                || isBlank(request.nombre()) || isBlank(request.descripcion()) || request.orden() == null) {
            throw new BusinessException("Todos los datos del factor son obligatorios");
        }
        if (request.orden() < 1) {
            throw new BusinessException("El número de orden debe ser mayor o igual a 1");
        }

        Competencia competencia = competenciaDAO.buscarPorId(request.idCompetencia())
                .filter(Competencia::estaActivo)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró una competencia activa con id " + request.idCompetencia()
                ));

        String codigo = request.codigo().trim().toUpperCase();
        String nombre = request.nombre().trim().toUpperCase();
        String descripcion = request.descripcion().trim().toUpperCase();

        if (factorDAO.existePorCodigo(codigo)) {
            throw new BusinessException("Ya existe un factor con el código " + codigo);
        }
        if (factorDAO.existePorNombre(nombre)) {
            throw new BusinessException("Ya existe un factor con el nombre " + nombre);
        }
        if (factorDAO.existeOrden(competencia.getId(), request.orden())) {
            throw new BusinessException(
                    "El número de orden " + request.orden() + " ya existe para la competencia " + competencia.getNombre()
            );
        }

        Factor factor = new Factor();
        factor.setIdCompetencia(competencia.getId());
        factor.setCodigo(codigo);
        factor.setNombre(nombre);
        factor.setDescripcion(descripcion);
        factor.setOrden(request.orden());
        factor.setActivo(true);

        factorDAO.insertar(factor);
        return FactorResponse.fromModel(factor);
    }

    public List<FactorResponse> obtenerFactoresPorCompetencia(Long idCompetencia) {
        return factorDAO.buscarActivosPorCompetencia(idCompetencia).stream()
                .map(FactorResponse::fromModel)
                .toList();
    }

    public List<FactorResponse> buscarFactores(String nombreCompetencia, String nombreFactor) {
        String filtroComp = isBlank(nombreCompetencia) ? null : nombreCompetencia.trim();
        String filtroFactor = isBlank(nombreFactor) ? null : nombreFactor.trim();
        return factorDAO.buscarPorFiltros(filtroComp, filtroFactor).stream()
                .map(FactorResponse::fromModel)
                .toList();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
