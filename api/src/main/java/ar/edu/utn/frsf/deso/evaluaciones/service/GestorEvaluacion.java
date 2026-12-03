package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.adapter.IExportadorResultados;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICandidatoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IConfiguracionSistemaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICuestionarioDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IEvaluacionDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IFactorDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IPerfilDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.CandidatoClaveDTO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.CompetenciaRequeridaResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.CrearEvaluacionRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.EvaluacionResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ValidacionCandidatosResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ValidacionCompetenciasResponse;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.exception.ResourceNotFoundException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Candidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.CompetenciaRequerida;
import ar.edu.utn.frsf.deso.evaluaciones.model.ConfiguracionSistema;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.Evaluacion;
import ar.edu.utn.frsf.deso.evaluaciones.model.Factor;
import ar.edu.utn.frsf.deso.evaluaciones.model.Perfil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Servicio de negocio responsable del Caso de Uso 25: Evaluar Candidatos.
 * Valida elegibilidad de candidatos y competencias del puesto, crea evaluaciones
 * con cuestionarios y claves aleatorias de 8 caracteres y delega la exportación a
 * {@link IExportadorResultados} (patrón Adapter).
 */
@Service
public class GestorEvaluacion {

    public static final String PARAM_PREGUNTAS_POR_FACTOR = "CANT_PREGUNTAS_POR_FACTOR";
    public static final String PARAM_PREGUNTAS_POR_BLOQUE = "CANT_PREGUNTAS_POR_BLOQUE";
    public static final String PARAM_TIEMPO_MAXIMO = "TIEMPO_MAXIMO_MINUTOS";

    private static final int DEFAULT_PREGUNTAS_POR_FACTOR = 2;
    private static final int DEFAULT_PREGUNTAS_POR_BLOQUE = 3;
    private static final int DEFAULT_TIEMPO_MAXIMO = 60;

    private static final int LONGITUD_CLAVE = 8;
    private static final String ALFABETO_CLAVE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final DateTimeFormatter EVAL_CODE_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final ICandidatoDAO candidatoDAO;
    private final IPerfilDAO perfilDAO;
    private final IFactorDAO factorDAO;
    private final IEvaluacionDAO evaluacionDAO;
    private final ICuestionarioDAO cuestionarioDAO;
    private final IConfiguracionSistemaDAO configuracionDAO;
    private final IExportadorResultados exportadorResultados;
    private final SecureRandom secureRandom = new SecureRandom();

    public GestorEvaluacion(ICandidatoDAO candidatoDAO,
                            IPerfilDAO perfilDAO,
                            IFactorDAO factorDAO,
                            IEvaluacionDAO evaluacionDAO,
                            ICuestionarioDAO cuestionarioDAO,
                            IConfiguracionSistemaDAO configuracionDAO,
                            IExportadorResultados exportadorResultados) {
        this.candidatoDAO = candidatoDAO;
        this.perfilDAO = perfilDAO;
        this.factorDAO = factorDAO;
        this.evaluacionDAO = evaluacionDAO;
        this.cuestionarioDAO = cuestionarioDAO;
        this.configuracionDAO = configuracionDAO;
        this.exportadorResultados = exportadorResultados;
    }

    /**
     * Valida que ninguno de los candidatos seleccionados posea un cuestionario ACTIVO o EN_PROCESO.
     *
     * @param idsCandidatos lista de identificadores de candidatos
     * @return resultado indicando elegibilidad y listado de candidatos bloqueados si hubiera
     */
    public ValidacionCandidatosResponse validarCandidatos(List<Long> idsCandidatos) {
        if (idsCandidatos == null || idsCandidatos.isEmpty()) {
            throw new BusinessException("Debe seleccionar uno o más candidatos");
        }
        Set<Long> idsUnicos = new LinkedHashSet<>(idsCandidatos);
        List<ValidacionCandidatosResponse.CandidatoBloqueadoDTO> bloqueados = new ArrayList<>();

        for (Long idCandidato : idsUnicos) {
            Candidato candidato = candidatoDAO.buscarPorId(idCandidato)
                    .filter(c -> !c.estaEliminado())
                    .orElseThrow(() -> new ResourceNotFoundException("No se encontró el candidato activo con id " + idCandidato));

            Optional<Cuestionario> activoOpt = cuestionarioDAO.buscarActivoPorCandidato(candidato.getId())
                    .filter(Cuestionario::estaVigenteParaIngreso);

            activoOpt.ifPresent(q -> bloqueados.add(new ValidacionCandidatosResponse.CandidatoBloqueadoDTO(
                    candidato.getId(),
                    candidato.getNroCandidato(),
                    candidato.getApellido(),
                    candidato.getNombre(),
                    candidato.getTipoDocumento().name(),
                    candidato.getNroDocumento(),
                    q.getEstado().name()
            )));
        }

        if (!bloqueados.isEmpty()) {
            String nombres = bloqueados.stream()
                    .map(b -> b.apellido() + ", " + b.nombre() + " (" + b.estadoCuestionario() + ")")
                    .collect(Collectors.joining("; "));
            return new ValidacionCandidatosResponse(
                    false,
                    "Los siguientes candidatos ya poseen un cuestionario activo o en proceso y no pueden ser evaluados nuevamente: " + nombres,
                    bloqueados
            );
        }

        return new ValidacionCandidatosResponse(
                true,
                "Todos los candidatos seleccionados se encuentran habilitados para ser evaluados",
                List.of()
        );
    }

    /**
     * Verifica que todas las competencias requeridas por un puesto tengan al menos un factor activo
     * con la cantidad mínima de preguntas activas (por defecto 2).
     *
     * @param idPerfil identificador del puesto o función
     * @return resultado con competencias requeridas y las no evaluables (si existen)
     */
    public ValidacionCompetenciasResponse validarCompetencias(Long idPerfil) {
        Perfil perfil = perfilDAO.buscarPorId(idPerfil)
                .filter(Perfil::estaActivo)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el puesto activo con id " + idPerfil));

        if (perfil.getCompetenciasRequeridas().isEmpty()) {
            throw new BusinessException("El puesto seleccionado no tiene competencias requeridas configuradas");
        }

        int minPreguntas = obtenerParametroEntero(PARAM_PREGUNTAS_POR_FACTOR, DEFAULT_PREGUNTAS_POR_FACTOR);
        List<String> noEvaluables = new ArrayList<>();

        for (CompetenciaRequerida cr : perfil.getCompetenciasRequeridas()) {
            List<Factor> factoresActivos = factorDAO.buscarActivosPorCompetencia(cr.getCompetencia().getId());
            boolean tieneFactorEvaluable = factoresActivos.stream()
                    .anyMatch(f -> cuestionarioDAO.buscarPreguntasActivasPorFactor(f.getId()).size() >= minPreguntas);
            if (!tieneFactorEvaluable) {
                noEvaluables.add(cr.getCompetencia().getNombre());
            }
        }

        List<CompetenciaRequeridaResponse> requeridasDTO = perfil.getCompetenciasRequeridas().stream()
                .map(CompetenciaRequeridaResponse::fromModel)
                .toList();

        if (!noEvaluables.isEmpty()) {
            return new ValidacionCompetenciasResponse(
                    perfil.getId(),
                    perfil.getCodigo(),
                    perfil.getNombre(),
                    perfil.getEmpresa() != null ? perfil.getEmpresa().getNombre() : "",
                    false,
                    "Las siguientes competencias no pueden ser evaluadas porque no poseen factores activos con al menos "
                            + minPreguntas + " preguntas activas: " + String.join(", ", noEvaluables),
                    requeridasDTO,
                    noEvaluables
            );
        }

        return new ValidacionCompetenciasResponse(
                perfil.getId(),
                perfil.getCodigo(),
                perfil.getNombre(),
                perfil.getEmpresa() != null ? perfil.getEmpresa().getNombre() : "",
                true,
                "Todas las competencias requeridas del puesto pueden ser evaluadas",
                requeridasDTO,
                List.of()
        );
    }

    /**
     * Inicia una nueva evaluación para el puesto y candidatos seleccionados, creando un
     * {@link Cuestionario} en estado {@link EstadoCuestionario#ACTIVO} con clave aleatoria de 8 caracteres
     * para cada candidato.
     *
     * @param request datos de la evaluación a crear
     * @return detalle de la evaluación creada y tabla de candidatos con sus claves
     */
    @Transactional
    public EvaluacionResponse iniciarEvaluacion(CrearEvaluacionRequest request) {
        if (request == null || request.idsCandidatos() == null || request.idsCandidatos().isEmpty()) {
            throw new BusinessException("Debe seleccionar uno o más candidatos");
        }
        if (request.idPerfil() == null) {
            throw new BusinessException("Debe seleccionar una función o puesto");
        }
        if (request.idConsultor() == null) {
            throw new BusinessException("Debe indicar el consultor autenticado");
        }

        ValidacionCandidatosResponse valCandidatos = validarCandidatos(request.idsCandidatos());
        if (!valCandidatos.validos()) {
            throw new BusinessException(valCandidatos.mensaje());
        }

        ValidacionCompetenciasResponse valCompetencias = validarCompetencias(request.idPerfil());
        if (!valCompetencias.evaluable()) {
            throw new BusinessException(valCompetencias.mensaje());
        }

        int cantPreguntasPorFactor = obtenerParametroEntero(PARAM_PREGUNTAS_POR_FACTOR, DEFAULT_PREGUNTAS_POR_FACTOR);
        int cantPreguntasPorBloque = obtenerParametroEntero(PARAM_PREGUNTAS_POR_BLOQUE, DEFAULT_PREGUNTAS_POR_BLOQUE);
        int tiempoMaximo = obtenerParametroEntero(PARAM_TIEMPO_MAXIMO, DEFAULT_TIEMPO_MAXIMO);

        LocalDateTime ahora = LocalDateTime.now();
        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setIdPerfil(request.idPerfil());
        evaluacion.setIdConsultor(request.idConsultor());
        evaluacion.setFechaCreacion(ahora);
        evaluacion.setNroEvaluacion(generarNumeroEvaluacion(ahora));

        if (!evaluacionDAO.insertar(evaluacion)) {
            throw new BusinessException("No se pudo registrar la evaluación en la base de datos");
        }

        Set<Long> idsUnicos = new LinkedHashSet<>(request.idsCandidatos());
        List<CandidatoClaveDTO> candidatosConClave = new ArrayList<>();

        for (Long idCandidato : idsUnicos) {
            Candidato candidato = candidatoDAO.buscarPorId(idCandidato)
                    .orElseThrow(() -> new ResourceNotFoundException("No se encontró el candidato con id " + idCandidato));

            String clave = generarClaveAleatoria();
            Cuestionario cuestionario = new Cuestionario();
            cuestionario.setIdEvaluacion(evaluacion.getId());
            cuestionario.setIdCandidato(candidato.getId());
            cuestionario.setIdConsultor(request.idConsultor());
            cuestionario.setFechaCreacion(ahora);
            cuestionario.setEstado(EstadoCuestionario.ACTIVO);
            cuestionario.setClaveIngreso(clave);
            cuestionario.setCantidadPreguntasPorFactor(cantPreguntasPorFactor);
            cuestionario.setCantidadPreguntasPorBloque(cantPreguntasPorBloque);
            cuestionario.setTiempoMaximo(tiempoMaximo);
            cuestionario.setCantidadAccesos(0);

            if (!cuestionarioDAO.insertar(cuestionario)) {
                throw new BusinessException("No se pudo crear el cuestionario para el candidato " + candidato.nombreCompleto());
            }

            candidatosConClave.add(new CandidatoClaveDTO(
                    candidato.getId(),
                    cuestionario.getId(),
                    candidato.getNroCandidato(),
                    candidato.getApellido(),
                    candidato.getNombre(),
                    candidato.getTipoDocumento().name(),
                    candidato.getNroDocumento(),
                    clave,
                    cuestionario.getEstado().name()
            ));
        }

        String nombreArchivo = exportadorResultados.generarNombreArchivo(valCompetencias.nombrePerfil(), ahora);
        return new EvaluacionResponse(
                evaluacion.getId(),
                evaluacion.getNroEvaluacion(),
                valCompetencias.idPerfil(),
                valCompetencias.codigoPerfil(),
                valCompetencias.nombrePerfil(),
                valCompetencias.nombreEmpresa(),
                ahora,
                nombreArchivo,
                candidatosConClave
        );
    }

    /**
     * Obtiene el detalle completo de una evaluación con sus candidatos y claves generadas.
     *
     * @param idEvaluacion identificador de la evaluación
     * @return respuesta detallada de la evaluación
     */
    public EvaluacionResponse obtenerEvaluacion(Long idEvaluacion) {
        Evaluacion evaluacion = evaluacionDAO.buscarPorId(idEvaluacion)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la evaluación con id " + idEvaluacion));
        Perfil perfil = perfilDAO.buscarPorId(evaluacion.getIdPerfil())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el puesto asociado a la evaluación"));

        List<Cuestionario> cuestionarios = cuestionarioDAO.buscarPorEvaluacion(idEvaluacion);
        List<CandidatoClaveDTO> candidatos = new ArrayList<>();
        for (Cuestionario q : cuestionarios) {
            Candidato c = candidatoDAO.buscarPorId(q.getIdCandidato())
                    .orElseThrow(() -> new ResourceNotFoundException("No se encontró el candidato con id " + q.getIdCandidato()));
            candidatos.add(new CandidatoClaveDTO(
                    c.getId(),
                    q.getId(),
                    c.getNroCandidato(),
                    c.getApellido(),
                    c.getNombre(),
                    c.getTipoDocumento().name(),
                    c.getNroDocumento(),
                    q.getClaveIngreso(),
                    q.getEstado().name()
            ));
        }

        String nombreArchivo = exportadorResultados.generarNombreArchivo(perfil.getNombre(), evaluacion.getFechaCreacion());
        return new EvaluacionResponse(
                evaluacion.getId(),
                evaluacion.getNroEvaluacion(),
                perfil.getId(),
                perfil.getCodigo(),
                perfil.getNombre(),
                perfil.getEmpresa() != null ? perfil.getEmpresa().getNombre() : "",
                evaluacion.getFechaCreacion(),
                nombreArchivo,
                candidatos
        );
    }

    /**
     * Genera el archivo Excel descargable con las claves de los candidatos de una evaluación
     * utilizando el patrón Adapter ({@link IExportadorResultados}).
     *
     * @param idEvaluacion identificador de la evaluación
     * @return nombre sugerido y contenido binario del libro Excel
     */
    public ArchivoExportado exportarClavesExcel(Long idEvaluacion) {
        EvaluacionResponse eval = obtenerEvaluacion(idEvaluacion);
        byte[] contenido = exportadorResultados.exportarExcel(eval.nombrePerfil(), eval.candidatos());
        return new ArchivoExportado(eval.nombreArchivoSugerido(), contenido);
    }

    /**
     * Genera una clave aleatoria alfanumérica de 8 caracteres.
     */
    public String generarClaveAleatoria() {
        StringBuilder sb = new StringBuilder(LONGITUD_CLAVE);
        for (int i = 0; i < LONGITUD_CLAVE; i++) {
            sb.append(ALFABETO_CLAVE.charAt(secureRandom.nextInt(ALFABETO_CLAVE.length())));
        }
        return sb.toString();
    }

    private String generarNumeroEvaluacion(LocalDateTime fecha) {
        String sufijo = generarClaveAleatoria().substring(0, 4);
        return "EVAL-" + EVAL_CODE_FMT.format(fecha) + "-" + sufijo;
    }

    private int obtenerParametroEntero(String parametro, int valorPorDefecto) {
        return configuracionDAO.buscarPorParametro(parametro)
                .map(ConfiguracionSistema::getValor)
                .map(valor -> {
                    try {
                        return Integer.parseInt(valor.trim());
                    } catch (NumberFormatException ex) {
                        return valorPorDefecto;
                    }
                })
                .orElse(valorPorDefecto);
    }

    /**
     * Contenedor de respuesta para descargas binarias de exportación.
     */
    public record ArchivoExportado(String nombreArchivo, byte[] contenido) {
    }
}
