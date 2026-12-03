package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.dao.ICandidatoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICuestionarioDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IEvaluacionDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IPerfilDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IResultadoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.CandidatoOrdenMeritoDTO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.EvaluacionResumenDTO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.OrdenMeritoResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.PuestoResumenOrdenMeritoDTO;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.exception.ResourceNotFoundException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Candidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.Evaluacion;
import ar.edu.utn.frsf.deso.evaluaciones.model.Perfil;
import ar.edu.utn.frsf.deso.evaluaciones.model.Resultado;
import ar.edu.utn.frsf.deso.evaluaciones.model.ResultadoCompetencia;
import ar.edu.utn.frsf.deso.evaluaciones.strategy.EstrategiaOrdenMerito;
import ar.edu.utn.frsf.deso.evaluaciones.strategy.OrdenMeritoPorPuntajeTotalStrategy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Servicio de negocio responsable del Caso de Uso 28: Emitir Orden de Mérito.
 * Utiliza el patrón Strategy ({@link EstrategiaOrdenMerito}) para clasificar y
 * ordenar a los candidatos según el criterio seleccionado.
 */
@Service
public class GestorReportes {

    private final IPerfilDAO perfilDAO;
    private final IEvaluacionDAO evaluacionDAO;
    private final ICuestionarioDAO cuestionarioDAO;
    private final ICandidatoDAO candidatoDAO;
    private final IResultadoDAO resultadoDAO;
    private final Map<String, EstrategiaOrdenMerito> estrategiasPorCodigo;

    public GestorReportes(IPerfilDAO perfilDAO,
                          IEvaluacionDAO evaluacionDAO,
                          ICuestionarioDAO cuestionarioDAO,
                          ICandidatoDAO candidatoDAO,
                          IResultadoDAO resultadoDAO,
                          List<EstrategiaOrdenMerito> estrategias) {
        this.perfilDAO = perfilDAO;
        this.evaluacionDAO = evaluacionDAO;
        this.cuestionarioDAO = cuestionarioDAO;
        this.candidatoDAO = candidatoDAO;
        this.resultadoDAO = resultadoDAO;
        this.estrategiasPorCodigo = new LinkedHashMap<>();
        if (estrategias != null) {
            for (EstrategiaOrdenMerito e : estrategias) {
                this.estrategiasPorCodigo.put(e.getCodigo().toUpperCase(), e);
            }
        }
    }

    /**
     * Busca puestos activos filtrando con criterio "contiene" por código, nombre y/o empresa,
     * adjuntando cantidad de evaluaciones, candidatos totales y evaluaciones completas.
     *
     * @param codigo  filtro opcional por código de puesto
     * @param nombre  filtro opcional por nombre de puesto
     * @param empresa filtro opcional por nombre de empresa
     * @return lista resumida de puestos que coinciden con los criterios
     */
    public List<PuestoResumenOrdenMeritoDTO> buscarPuestos(String codigo, String nombre, String empresa) {
        List<Perfil> perfiles = perfilDAO.buscarActivos();
        List<PuestoResumenOrdenMeritoDTO> resultado = new ArrayList<>();

        for (Perfil p : perfiles) {
            if (!coincide(p, codigo, nombre, empresa)) {
                continue;
            }
            List<Evaluacion> evaluaciones = evaluacionDAO.buscarPorPerfil(p.getId());
            int totalCandidatos = 0;
            int totalCompletas = 0;
            for (Evaluacion ev : evaluaciones) {
                List<Cuestionario> cuestionarios = cuestionarioDAO.buscarPorEvaluacion(ev.getId());
                totalCandidatos += cuestionarios.size();
                totalCompletas += (int) cuestionarios.stream().filter(Cuestionario::estaCompleto).count();
            }
            resultado.add(new PuestoResumenOrdenMeritoDTO(
                    p.getId(),
                    p.getCodigo(),
                    p.getNombre(),
                    p.getEmpresa() != null ? p.getEmpresa().getNombre() : "",
                    evaluaciones.size(),
                    totalCandidatos,
                    totalCompletas
            ));
        }
        return resultado;
    }

    /**
     * Lista las evaluaciones registradas para un puesto determinado.
     *
     * @param idPerfil identificador del puesto
     * @return resumen de evaluaciones del puesto
     */
    public List<EvaluacionResumenDTO> obtenerEvaluacionesPorPuesto(Long idPerfil) {
        perfilDAO.buscarPorId(idPerfil)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el puesto con id " + idPerfil));

        List<Evaluacion> evaluaciones = evaluacionDAO.buscarPorPerfil(idPerfil);
        List<EvaluacionResumenDTO> lista = new ArrayList<>();
        for (Evaluacion ev : evaluaciones) {
            List<Cuestionario> cuestionarios = cuestionarioDAO.buscarPorEvaluacion(ev.getId());
            int completas = (int) cuestionarios.stream().filter(Cuestionario::estaCompleto).count();
            lista.add(new EvaluacionResumenDTO(
                    ev.getId(),
                    ev.getNroEvaluacion(),
                    ev.getFechaCreacion(),
                    cuestionarios.size(),
                    completas
            ));
        }
        return lista;
    }

    /**
     * Emite el reporte de Orden de Mérito para un puesto y una lista de evaluaciones
     * (o todas si la lista es nula o vacía).
     *
     * @param idPerfil        identificador del puesto
     * @param idsEvaluaciones evaluaciones a incluir (vacío o nulo implica TODAS)
     * @param criterio        código de estrategia de ordenamiento (por defecto {@code PUNTAJE_TOTAL})
     * @return reporte clasificado en orden de mérito, completos sin mínimos y otros estados
     */
    public OrdenMeritoResponse emitirOrdenMerito(Long idPerfil, List<Long> idsEvaluaciones, String criterio) {
        Perfil perfil = perfilDAO.buscarPorId(idPerfil)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el puesto con id " + idPerfil));

        List<Evaluacion> evaluacionesPuesto = evaluacionDAO.buscarPorPerfil(idPerfil);
        if (evaluacionesPuesto.isEmpty()) {
            throw new BusinessException(
                    "El puesto seleccionado no posee evaluaciones registradas. No es posible emitir el Orden de Mérito.");
        }

        boolean incluyeTodas = idsEvaluaciones == null || idsEvaluaciones.isEmpty();
        List<Evaluacion> seleccionadas;
        if (incluyeTodas) {
            seleccionadas = evaluacionesPuesto;
        } else {
            Set<Long> setIds = Set.copyOf(idsEvaluaciones);
            seleccionadas = evaluacionesPuesto.stream()
                    .filter(ev -> setIds.contains(ev.getId()))
                    .toList();
            if (seleccionadas.isEmpty()) {
                throw new BusinessException("Las evaluaciones seleccionadas no corresponden al puesto indicado");
            }
        }

        EstrategiaOrdenMerito estrategia = resolverEstrategia(criterio);
        List<CandidatoOrdenMeritoDTO> items = new ArrayList<>();

        for (Evaluacion ev : seleccionadas) {
            List<Cuestionario> cuestionarios = cuestionarioDAO.buscarPorEvaluacion(ev.getId());
            for (Cuestionario q : cuestionarios) {
                Candidato candidato = candidatoDAO.buscarPorId(q.getIdCandidato())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "No se encontró el candidato con id " + q.getIdCandidato()));
                items.add(construirItem(ev, q, candidato));
            }
        }

        EstrategiaOrdenMerito.ResultadoClasificacion clasificacion = estrategia.clasificarYOrdenar(items);

        String etiquetaEvaluaciones = incluyeTodas || seleccionadas.size() == evaluacionesPuesto.size()
                ? "TODAS"
                : seleccionadas.stream().map(Evaluacion::getNroEvaluacion).collect(Collectors.joining(", "));

        return new OrdenMeritoResponse(
                perfil.getId(),
                perfil.getCodigo(),
                perfil.getNombre(),
                perfil.getEmpresa() != null ? perfil.getEmpresa().getNombre() : "",
                LocalDateTime.now(),
                etiquetaEvaluaciones,
                estrategia.getCodigo(),
                estrategia.getDescripcion(),
                clasificacion.ordenDeMerito(),
                clasificacion.completosSinMinimos(),
                clasificacion.otrosEstados()
        );
    }

    private CandidatoOrdenMeritoDTO construirItem(Evaluacion ev, Cuestionario q, Candidato c) {
        boolean esCompleto = q.getEstado() == EstadoCuestionario.COMPLETO;
        Double puntajeTotal = null;
        Double porcentajeLogro = null;
        boolean alcanzaMinimos = false;

        if (esCompleto) {
            Optional<Resultado> resOpt = resultadoDAO.buscarPorCuestionario(q.getId());
            if (resOpt.isPresent() && !resOpt.get().getCompetencias().isEmpty()) {
                List<ResultadoCompetencia> comps = resOpt.get().getCompetencias();
                double suma = comps.stream().mapToDouble(ResultadoCompetencia::getPuntajeObtenido).sum();
                double promLogro = comps.stream().mapToDouble(ResultadoCompetencia::porcentajeLogro).average().orElse(0.0);
                puntajeTotal = redondear(suma);
                porcentajeLogro = redondear(promLogro);
                alcanzaMinimos = comps.stream().allMatch(ResultadoCompetencia::alcanzaMinimo);
            } else {
                puntajeTotal = 0.0;
                porcentajeLogro = 0.0;
            }
        }

        return new CandidatoOrdenMeritoDTO(
                null,
                c.getId(),
                q.getId(),
                ev.getNroEvaluacion(),
                c.getTipoDocumento().name(),
                c.getNroDocumento(),
                c.getApellido(),
                c.getNombre(),
                q.getEstado().name(),
                puntajeTotal,
                porcentajeLogro,
                alcanzaMinimos,
                q.getFechaInicio(),
                q.getFechaFin(),
                q.getFechaUltimoAcceso(),
                q.getCantidadAccesos() != null ? q.getCantidadAccesos() : 0
        );
    }

    private EstrategiaOrdenMerito resolverEstrategia(String criterio) {
        String clave = (criterio == null || criterio.isBlank())
                ? OrdenMeritoPorPuntajeTotalStrategy.CODIGO
                : criterio.trim().toUpperCase();
        EstrategiaOrdenMerito estrategia = estrategiasPorCodigo.get(clave);
        if (estrategia == null) {
            throw new BusinessException("Criterio de ordenamiento no soportado: " + criterio
                    + ". Opciones válidas: " + String.join(", ", estrategiasPorCodigo.keySet()));
        }
        return estrategia;
    }

    private static boolean coincide(Perfil p, String codigo, String nombre, String empresa) {
        boolean okCodigo = codigo == null || codigo.isBlank()
                || (p.getCodigo() != null && p.getCodigo().toUpperCase().contains(codigo.trim().toUpperCase()));
        boolean okNombre = nombre == null || nombre.isBlank()
                || (p.getNombre() != null && p.getNombre().toUpperCase().contains(nombre.trim().toUpperCase()));
        boolean okEmpresa = empresa == null || empresa.isBlank()
                || (p.getEmpresa() != null && p.getEmpresa().getNombre() != null
                && p.getEmpresa().getNombre().toUpperCase().contains(empresa.trim().toUpperCase()));
        return okCodigo && okNombre && okEmpresa;
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
