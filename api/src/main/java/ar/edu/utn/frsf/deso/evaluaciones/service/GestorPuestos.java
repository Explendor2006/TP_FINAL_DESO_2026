package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.dao.ICompetenciaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IEmpresaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IPerfilDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaPuestoRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.CompetenciaRequeridaRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.EmpresaResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.PuestoResponse;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.exception.ResourceNotFoundException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Competencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.CompetenciaRequerida;
import ar.edu.utn.frsf.deso.evaluaciones.model.Empresa;
import ar.edu.utn.frsf.deso.evaluaciones.model.Perfil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Servicio de negocio responsable de la gestión de Puestos o Funciones (CU 09).
 */
@Service
public class GestorPuestos {

    private final IPerfilDAO perfilDAO;
    private final IEmpresaDAO empresaDAO;
    private final ICompetenciaDAO competenciaDAO;

    public GestorPuestos(IPerfilDAO perfilDAO, IEmpresaDAO empresaDAO, ICompetenciaDAO competenciaDAO) {
        this.perfilDAO = perfilDAO;
        this.empresaDAO = empresaDAO;
        this.competenciaDAO = competenciaDAO;
    }

    public List<EmpresaResponse> listarEmpresas() {
        return empresaDAO.listarTodas().stream()
                .map(EmpresaResponse::fromModel)
                .toList();
    }

    public List<PuestoResponse> listarPuestosActivos() {
        return perfilDAO.buscarActivos().stream()
                .map(PuestoResponse::fromModel)
                .toList();
    }

    /**
     * Crea un nuevo puesto o función con sus competencias y ponderaciones mínimas (CU 09).
     */
    @Transactional
    public PuestoResponse altaPuesto(AltaPuestoRequest request) {
        validarDatosBasicos(request);

        String codigo = request.codigo().trim().toUpperCase();
        String nombre = request.nombre().trim().toUpperCase();
        String descripcion = request.descripcion().trim().toUpperCase();

        if (perfilDAO.existePorCodigo(codigo)) {
            throw new BusinessException("Ya existe un puesto con el código " + codigo);
        }
        if (perfilDAO.existePorNombre(nombre)) {
            throw new BusinessException("Ya existe un puesto con el nombre " + nombre);
        }

        Empresa empresa = empresaDAO.buscarPorId(request.idEmpresa())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró la empresa con id " + request.idEmpresa()
                ));

        List<CompetenciaRequerida> competenciasRequeridas = construirCompetenciasRequeridas(request.competencias());

        Perfil perfil = new Perfil();
        perfil.setCodigo(codigo);
        perfil.setNombre(nombre);
        perfil.setDescripcion(descripcion);
        perfil.setEmpresa(empresa);
        perfil.setActivo(true);
        perfil.setCompetenciasRequeridas(competenciasRequeridas);

        perfilDAO.insertar(perfil);
        return PuestoResponse.fromModel(perfil);
    }

    private void validarDatosBasicos(AltaPuestoRequest request) {
        if (request == null || isBlank(request.codigo()) || isBlank(request.nombre())
                || isBlank(request.descripcion()) || request.idEmpresa() == null
                || request.competencias() == null || request.competencias().isEmpty()) {
            throw new BusinessException(
                    "Todos los datos del puesto y al menos una competencia requerida son obligatorios"
            );
        }
    }

    private List<CompetenciaRequerida> construirCompetenciasRequeridas(List<CompetenciaRequeridaRequest> items) {
        Set<Long> idsVistos = new HashSet<>();
        List<CompetenciaRequerida> resultado = new ArrayList<>();

        for (CompetenciaRequeridaRequest item : items) {
            if (item == null || item.idCompetencia() == null || item.puntajeMinimo() == null) {
                throw new BusinessException("Cada competencia requerida debe indicar su id y ponderación");
            }
            if (!idsVistos.add(item.idCompetencia())) {
                throw new BusinessException("Cada competencia puede existir una sola vez para cada puesto");
            }
            if (item.puntajeMinimo() < 0.0 || item.puntajeMinimo() > 10.0) {
                throw new BusinessException("Las ponderaciones deben ser valores entre 0 y 10");
            }

            Competencia competencia = competenciaDAO.buscarPorId(item.idCompetencia())
                    .filter(Competencia::estaActivo)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No se encontró una competencia activa con id " + item.idCompetencia()
                    ));

            CompetenciaRequerida req = new CompetenciaRequerida();
            req.setCompetencia(competencia);
            req.setPuntajeMinimo(item.puntajeMinimo());
            resultado.add(req);
        }
        return resultado;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
