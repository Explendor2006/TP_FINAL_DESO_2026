package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IConfiguracionSistemaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICuestionarioDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IEvaluacionDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IFactorDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IPerfilDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IResultadoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.CuestionarioEstadoResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ResponderBloqueRequest;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.exception.ResourceNotFoundException;
import ar.edu.utn.frsf.deso.evaluaciones.model.BloqueCuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.CompetenciaRequerida;
import ar.edu.utn.frsf.deso.evaluaciones.model.ConfiguracionSistema;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.Evaluacion;
import ar.edu.utn.frsf.deso.evaluaciones.model.Factor;
import ar.edu.utn.frsf.deso.evaluaciones.model.OpcionRespuesta;
import ar.edu.utn.frsf.deso.evaluaciones.model.Perfil;
import ar.edu.utn.frsf.deso.evaluaciones.model.Pregunta;
import ar.edu.utn.frsf.deso.evaluaciones.model.RespuestaCandidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.Resultado;
import ar.edu.utn.frsf.deso.evaluaciones.model.ResultadoCompetencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.ResultadoFactor;
import ar.edu.utn.frsf.deso.evaluaciones.state.EstadoCuestionarioState;
import ar.edu.utn.frsf.deso.evaluaciones.state.EstadoCuestionarioStateFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Servicio de negocio responsable del Caso de Uso 26: Completar Cuestionario.
 * Gestiona el ciclo de vida del cuestionario mediante el patrón State
 * ({@link EstadoCuestionarioState}), genera bloques aleatorios persistidos,
 * controla vencimientos y accesos, y calcula los puntajes finales al completar el último bloque.
 */
@Service
public class GestorCuestionario {

    public static final String PARAM_TIEMPO_ACTIVO_HORAS = "TIEMPO_MAXIMO_ACTIVO_HORAS";
    public static final String PARAM_MAX_ACCESOS = "CANTIDAD_MAXIMA_ACCESOS";
    public static final String PARAM_INSTRUCCIONES = "INSTRUCCIONES_CUESTIONARIO";

    private static final int DEFAULT_TIEMPO_ACTIVO_HORAS = 72;
    private static final int DEFAULT_MAX_ACCESOS = 3;
    private static final String DEFAULT_INSTRUCCIONES =
            "Lea atentamente cada pregunta y seleccione la opción que mejor lo represente. "
                    + "Una vez confirmado un bloque no podrá volver atrás.";

    private final ICuestionarioDAO cuestionarioDAO;
    private final IEvaluacionDAO evaluacionDAO;
    private final IPerfilDAO perfilDAO;
    private final IFactorDAO factorDAO;
    private final IResultadoDAO resultadoDAO;
    private final IConfiguracionSistemaDAO configuracionDAO;
    private final EstadoCuestionarioStateFactory stateFactory;
    private final Clock clock;

    @Autowired
    public GestorCuestionario(ICuestionarioDAO cuestionarioDAO,
                              IEvaluacionDAO evaluacionDAO,
                              IPerfilDAO perfilDAO,
                              IFactorDAO factorDAO,
                              IResultadoDAO resultadoDAO,
                              IConfiguracionSistemaDAO configuracionDAO,
                              EstadoCuestionarioStateFactory stateFactory) {
        this(cuestionarioDAO, evaluacionDAO, perfilDAO, factorDAO, resultadoDAO,
                configuracionDAO, stateFactory, Clock.systemDefaultZone());
    }

    GestorCuestionario(ICuestionarioDAO cuestionarioDAO,
                       IEvaluacionDAO evaluacionDAO,
                       IPerfilDAO perfilDAO,
                       IFactorDAO factorDAO,
                       IResultadoDAO resultadoDAO,
                       IConfiguracionSistemaDAO configuracionDAO,
                       EstadoCuestionarioStateFactory stateFactory,
                       Clock clock) {
        this.cuestionarioDAO = cuestionarioDAO;
        this.evaluacionDAO = evaluacionDAO;
        this.perfilDAO = perfilDAO;
        this.factorDAO = factorDAO;
        this.resultadoDAO = resultadoDAO;
        this.configuracionDAO = configuracionDAO;
        this.stateFactory = stateFactory;
        this.clock = clock;
    }

    /**
     * Consulta el estado del cuestionario al ingresar o retomar el candidato.
     * Verifica vencimientos de tiempo y límite de accesos; si está {@code EN_PROCESO},
     * registra el reingreso y posiciona en el primer bloque no respondido.
     *
     * @param idCuestionario  identificador del cuestionario
     * @param registrarAcceso indica si el ingreso debe incrementar {@code cantidadAccesos} cuando está {@code EN_PROCESO}
     * @return estado actual y bloque correspondiente (o instrucciones si está {@code ACTIVO})
     */
    @Transactional
    public CuestionarioEstadoResponse obtenerEstadoActual(Long idCuestionario, boolean registrarAcceso) {
        Cuestionario cuestionario = buscarCuestionario(idCuestionario);
        Perfil perfil = obtenerPerfilDeCuestionario(cuestionario);
        LocalDateTime ahora = LocalDateTime.now(clock);

        int tiempoActivoHoras = obtenerParametroEntero(PARAM_TIEMPO_ACTIVO_HORAS, DEFAULT_TIEMPO_ACTIVO_HORAS);
        int maxAccesos = obtenerParametroEntero(PARAM_MAX_ACCESOS, DEFAULT_MAX_ACCESOS);

        EstadoCuestionarioState state = stateFactory.obtener(cuestionario.getEstado());
        Optional<EstadoCuestionario> vencidoOpt = state.verificarVencimiento(
                cuestionario, ahora, tiempoActivoHoras, maxAccesos, registrarAcceso);

        if (vencidoOpt.isPresent()) {
            cerrarPorVencimiento(cuestionario, vencidoOpt.get(), ahora);
            return construirRespuesta(cuestionario, perfil, List.of(), null, maxAccesos, ahora);
        }

        if (cuestionario.getEstado() == EstadoCuestionario.EN_PROCESO) {
            if (registrarAcceso) {
                state.registrarReingreso(cuestionario, ahora);
                cuestionarioDAO.actualizar(cuestionario);
            }
            List<BloqueCuestionario> bloques = cuestionarioDAO.buscarBloquesPorCuestionario(cuestionario.getId());
            BloqueCuestionario pendiente = buscarPrimerBloquePendiente(bloques).orElse(null);
            return construirRespuesta(cuestionario, perfil, bloques, pendiente, maxAccesos, ahora);
        }

        List<BloqueCuestionario> bloques = cuestionario.getEstado() == EstadoCuestionario.COMPLETO
                ? cuestionarioDAO.buscarBloquesPorCuestionario(cuestionario.getId())
                : List.of();
        return construirRespuesta(cuestionario, perfil, bloques, null, maxAccesos, ahora);
    }

    /**
     * Inicia un cuestionario en estado {@code ACTIVO} cuando el candidato acepta las instrucciones:
     * selecciona aleatoriamente {@code cantPreguntasPorFactor} preguntas activas por cada factor evaluable,
     * las mezcla, las agrupa en bloques de {@code cantPreguntasPorBloque}, persiste los bloques y
     * transiciona el estado a {@code EN_PROCESO}.
     *
     * @param idCuestionario identificador del cuestionario
     * @return estado actualizado con el primer bloque listo para responder
     */
    @Transactional
    public CuestionarioEstadoResponse iniciarCuestionario(Long idCuestionario) {
        Cuestionario cuestionario = buscarCuestionario(idCuestionario);
        Perfil perfil = obtenerPerfilDeCuestionario(cuestionario);
        LocalDateTime ahora = LocalDateTime.now(clock);

        int tiempoActivoHoras = obtenerParametroEntero(PARAM_TIEMPO_ACTIVO_HORAS, DEFAULT_TIEMPO_ACTIVO_HORAS);
        int maxAccesos = obtenerParametroEntero(PARAM_MAX_ACCESOS, DEFAULT_MAX_ACCESOS);

        EstadoCuestionarioState state = stateFactory.obtener(cuestionario.getEstado());
        Optional<EstadoCuestionario> vencidoOpt = state.verificarVencimiento(
                cuestionario, ahora, tiempoActivoHoras, maxAccesos, true);
        if (vencidoOpt.isPresent()) {
            cerrarPorVencimiento(cuestionario, vencidoOpt.get(), ahora);
            return construirRespuesta(cuestionario, perfil, List.of(), null, maxAccesos, ahora);
        }

        // Si ya estaba EN_PROCESO, retomar sin regenerar bloques
        if (cuestionario.getEstado() == EstadoCuestionario.EN_PROCESO) {
            List<BloqueCuestionario> existentes = cuestionarioDAO.buscarBloquesPorCuestionario(cuestionario.getId());
            BloqueCuestionario pendiente = buscarPrimerBloquePendiente(existentes).orElse(null);
            return construirRespuesta(cuestionario, perfil, existentes, pendiente, maxAccesos, ahora);
        }

        int cantPorFactor = cuestionario.getCantidadPreguntasPorFactor() != null
                ? cuestionario.getCantidadPreguntasPorFactor() : 2;
        int cantPorBloque = cuestionario.getCantidadPreguntasPorBloque() != null
                ? cuestionario.getCantidadPreguntasPorBloque() : 3;

        List<Pregunta> seleccionadas = seleccionarPreguntasAleatorias(perfil, cantPorFactor);
        if (seleccionadas.isEmpty()) {
            throw new BusinessException("No hay suficientes preguntas activas para generar este cuestionario");
        }

        Collections.shuffle(seleccionadas);
        List<BloqueCuestionario> bloques = agruparEnBloques(cuestionario.getId(), seleccionadas, cantPorBloque);

        state.iniciar(cuestionario, ahora);
        cuestionarioDAO.guardarBloques(cuestionario.getId(), bloques);
        cuestionarioDAO.actualizar(cuestionario);

        return construirRespuesta(cuestionario, perfil, bloques, bloques.get(0), maxAccesos, ahora);
    }

    /**
     * Registra las respuestas del candidato para el bloque actual.
     * Valida tiempo máximo, orden secuencial (no permite volver a bloques ya contestados) y
     * completitud de todas las preguntas del bloque. Si era el último bloque, calcula y persiste
     * {@link Resultado}, {@link ResultadoCompetencia} y {@link ResultadoFactor} pasando a {@code COMPLETO}.
     *
     * @param idCuestionario identificador del cuestionario
     * @param idBloque       identificador del bloque a responder
     * @param request        respuestas elegidas por el candidato
     * @return siguiente bloque pendiente o estado final {@code COMPLETO} / {@code INCOMPLETO}
     */
    @Transactional
    public CuestionarioEstadoResponse responderBloque(Long idCuestionario,
                                                      Long idBloque,
                                                      ResponderBloqueRequest request) {
        Cuestionario cuestionario = buscarCuestionario(idCuestionario);
        Perfil perfil = obtenerPerfilDeCuestionario(cuestionario);
        LocalDateTime ahora = LocalDateTime.now(clock);

        int tiempoActivoHoras = obtenerParametroEntero(PARAM_TIEMPO_ACTIVO_HORAS, DEFAULT_TIEMPO_ACTIVO_HORAS);
        int maxAccesos = obtenerParametroEntero(PARAM_MAX_ACCESOS, DEFAULT_MAX_ACCESOS);

        EstadoCuestionarioState state = stateFactory.obtener(cuestionario.getEstado());
        state.validarPermiteResponder(cuestionario);

        // Durante el envío de un bloque solo validamos vencimiento de tiempo (no límite de nuevos accesos)
        Optional<EstadoCuestionario> vencidoOpt = state.verificarVencimiento(
                cuestionario, ahora, tiempoActivoHoras, maxAccesos, false);
        if (vencidoOpt.isPresent()) {
            cerrarPorVencimiento(cuestionario, vencidoOpt.get(), ahora);
            return construirRespuesta(cuestionario, perfil, List.of(), null, maxAccesos, ahora);
        }

        List<BloqueCuestionario> bloques = cuestionarioDAO.buscarBloquesPorCuestionario(cuestionario.getId());
        BloqueCuestionario bloqueActual = buscarPrimerBloquePendiente(bloques)
                .orElseThrow(() -> new BusinessException("No existen bloques pendientes en este cuestionario"));

        if (!bloqueActual.getId().equals(idBloque)) {
            throw new BusinessException("Solo puede responder el bloque actual en curso; no es posible volver a bloques anteriores");
        }

        Map<Long, Long> seleccionPorPregunta = new HashMap<>();
        if (request != null && request.respuestas() != null) {
            for (ResponderBloqueRequest.RespuestaItemRequest item : request.respuestas()) {
                seleccionPorPregunta.put(item.idPregunta(), item.idOpcion());
            }
        }

        List<Long> idsPreguntasBloque = bloqueActual.getRespuestas().stream()
                .map(RespuestaCandidato::getIdPregunta)
                .toList();
        Map<Long, Pregunta> preguntasPorId = cuestionarioDAO.buscarPreguntasPorIds(idsPreguntasBloque).stream()
                .collect(Collectors.toMap(Pregunta::getId, Function.identity()));

        List<String> faltantes = new ArrayList<>();
        for (RespuestaCandidato resp : bloqueActual.getRespuestas()) {
            Pregunta pregunta = preguntasPorId.get(resp.getIdPregunta());
            Long idOpcion = seleccionPorPregunta.get(resp.getIdPregunta());
            boolean opcionValida = idOpcion != null
                    && pregunta != null
                    && pregunta.getOpciones().stream().anyMatch(op -> op.getId().equals(idOpcion));
            if (!opcionValida) {
                String etiqueta = pregunta != null ? pregunta.getNombre() : ("Pregunta #" + resp.getOrden());
                faltantes.add("Pregunta " + resp.getOrden() + " (" + etiqueta + ")");
            }
        }

        if (!faltantes.isEmpty()) {
            throw new BusinessException("Debe responder todas las preguntas del bloque antes de continuar. Faltan: "
                    + String.join(", ", faltantes));
        }

        for (RespuestaCandidato resp : bloqueActual.getRespuestas()) {
            resp.setIdOpcionSeleccionada(seleccionPorPregunta.get(resp.getIdPregunta()));
            resp.setFechaRespuesta(ahora);
        }
        bloqueActual.setCompletado(true);
        cuestionarioDAO.actualizarBloqueYRespuestas(bloqueActual);

        Optional<BloqueCuestionario> siguienteOpt = buscarPrimerBloquePendiente(bloques);
        if (siguienteOpt.isPresent()) {
            return construirRespuesta(cuestionario, perfil, bloques, siguienteOpt.get(), maxAccesos, ahora);
        }

        // Último bloque completado: calcular puntajes y persistir Resultado
        Resultado resultado = calcularResultado(cuestionario, perfil, bloques, ahora);
        resultadoDAO.insertar(resultado);

        state.finalizar(cuestionario, ahora);
        cuestionarioDAO.actualizar(cuestionario);

        return construirRespuesta(cuestionario, perfil, bloques, null, maxAccesos, ahora);
    }

    private List<Pregunta> seleccionarPreguntasAleatorias(Perfil perfil, int cantPorFactor) {
        List<Pregunta> seleccionadas = new ArrayList<>();
        for (CompetenciaRequerida cr : perfil.getCompetenciasRequeridas()) {
            List<Factor> factoresActivos = factorDAO.buscarActivosPorCompetencia(cr.getCompetencia().getId());
            for (Factor factor : factoresActivos) {
                List<Pregunta> delFactor = new ArrayList<>(cuestionarioDAO.buscarPreguntasActivasPorFactor(factor.getId()));
                if (delFactor.size() >= cantPorFactor) {
                    Collections.shuffle(delFactor);
                    seleccionadas.addAll(delFactor.subList(0, cantPorFactor));
                }
            }
        }
        return seleccionadas;
    }

    private List<BloqueCuestionario> agruparEnBloques(Long idCuestionario, List<Pregunta> preguntas, int cantPorBloque) {
        int tamBloque = Math.max(1, cantPorBloque);
        List<BloqueCuestionario> bloques = new ArrayList<>();
        int numBloque = 1;
        for (int i = 0; i < preguntas.size(); i += tamBloque) {
            List<Pregunta> sub = preguntas.subList(i, Math.min(i + tamBloque, preguntas.size()));
            BloqueCuestionario bloque = new BloqueCuestionario();
            bloque.setIdCuestionario(idCuestionario);
            bloque.setNumero(numBloque++);
            bloque.setCompletado(false);

            List<RespuestaCandidato> respuestas = new ArrayList<>();
            int orden = 1;
            for (Pregunta p : sub) {
                RespuestaCandidato r = new RespuestaCandidato();
                r.setIdPregunta(p.getId());
                r.setOrden(orden++);
                respuestas.add(r);
            }
            bloque.setRespuestas(respuestas);
            bloques.add(bloque);
        }
        return bloques;
    }

    /**
     * Algoritmo oficial de cálculo de puntajes (CU 26):
     * - Puntaje Factor = (suma de ponderaciones de las respuestas elegidas del factor) / cantPreguntasPorFactor (2)
     * - Puntaje Competencia = promedio de los puntajes de sus factores evaluados
     */
    private Resultado calcularResultado(Cuestionario cuestionario,
                                        Perfil perfil,
                                        List<BloqueCuestionario> bloques,
                                        LocalDateTime ahora) {
        List<RespuestaCandidato> todasRespuestas = bloques.stream()
                .flatMap(b -> b.getRespuestas().stream())
                .toList();

        Set<Long> idsPreguntas = todasRespuestas.stream()
                .map(RespuestaCandidato::getIdPregunta)
                .collect(Collectors.toSet());

        Map<Long, Pregunta> preguntasPorId = cuestionarioDAO.buscarPreguntasPorIds(idsPreguntas).stream()
                .collect(Collectors.toMap(Pregunta::getId, Function.identity()));

        Map<Long, List<Double>> puntajesPorFactor = new LinkedHashMap<>();
        for (RespuestaCandidato resp : todasRespuestas) {
            Pregunta p = preguntasPorId.get(resp.getIdPregunta());
            if (p == null) {
                continue;
            }
            double puntaje = p.getOpciones().stream()
                    .filter(op -> op.getId().equals(resp.getIdOpcionSeleccionada()))
                    .map(OpcionRespuesta::getPuntaje)
                    .findFirst()
                    .orElse(0.0);
            puntajesPorFactor.computeIfAbsent(p.getIdFactor(), k -> new ArrayList<>()).add(puntaje);
        }

        int divisorFactor = cuestionario.getCantidadPreguntasPorFactor() != null
                && cuestionario.getCantidadPreguntasPorFactor() > 0
                ? cuestionario.getCantidadPreguntasPorFactor()
                : 2;

        Resultado resultado = new Resultado();
        resultado.setIdCuestionario(cuestionario.getId());
        resultado.setFechaCalculo(ahora);

        List<ResultadoCompetencia> resultadosComp = new ArrayList<>();
        for (CompetenciaRequerida cr : perfil.getCompetenciasRequeridas()) {
            List<Factor> factoresComp = factorDAO.buscarActivosPorCompetencia(cr.getCompetencia().getId());
            List<ResultadoFactor> resultadosFactor = new ArrayList<>();

            for (Factor f : factoresComp) {
                List<Double> puntajes = puntajesPorFactor.get(f.getId());
                if (puntajes == null || puntajes.isEmpty()) {
                    continue;
                }
                double sumaFactor = puntajes.stream().mapToDouble(Double::doubleValue).sum();
                double totalFactor = redondear(sumaFactor / divisorFactor);

                ResultadoFactor rf = new ResultadoFactor();
                rf.setIdFactor(f.getId());
                rf.setPuntajeObtenido(totalFactor);
                resultadosFactor.add(rf);
            }

            if (resultadosFactor.isEmpty()) {
                continue;
            }

            double promedioComp = resultadosFactor.stream()
                    .mapToDouble(ResultadoFactor::getPuntajeObtenido)
                    .average()
                    .orElse(0.0);

            ResultadoCompetencia rc = new ResultadoCompetencia();
            rc.setIdCompetencia(cr.getCompetencia().getId());
            rc.setPuntajeRequerido(cr.getPuntajeMinimo());
            rc.setPuntajeObtenido(redondear(promedioComp));
            rc.setFactores(resultadosFactor);
            resultadosComp.add(rc);
        }

        resultado.setCompetencias(resultadosComp);
        return resultado;
    }

    private CuestionarioEstadoResponse construirRespuesta(Cuestionario c,
                                                          Perfil perfil,
                                                          List<BloqueCuestionario> bloques,
                                                          BloqueCuestionario bloqueActual,
                                                          int maxAccesos,
                                                          LocalDateTime ahora) {
        EstadoCuestionarioState state = stateFactory.obtener(c.getEstado());
        String instrucciones = obtenerParametroTexto(PARAM_INSTRUCCIONES, DEFAULT_INSTRUCCIONES);

        long tiempoRestanteSegundos = calcularTiempoRestanteSegundos(c, ahora);
        int totalBloques = bloques.size();
        long completados = bloques.stream().filter(BloqueCuestionario::estaCompletado).count();
        double porcentajeAvance = totalBloques == 0
                ? (c.estaCompleto() ? 100.0 : 0.0)
                : redondear((completados * 100.0) / totalBloques);

        CuestionarioEstadoResponse.BloqueDTO bloqueDTO = null;
        Integer numeroBloqueActual = null;
        boolean esUltimoBloque = false;

        if (bloqueActual != null) {
            numeroBloqueActual = bloqueActual.getNumero();
            esUltimoBloque = bloques.stream().filter(b -> !b.estaCompletado()).count() == 1;

            List<Long> idsPreguntas = bloqueActual.getRespuestas().stream()
                    .map(RespuestaCandidato::getIdPregunta)
                    .toList();
            Map<Long, Pregunta> preguntasPorId = cuestionarioDAO.buscarPreguntasPorIds(idsPreguntas).stream()
                    .collect(Collectors.toMap(Pregunta::getId, Function.identity()));

            List<CuestionarioEstadoResponse.PreguntaBloqueDTO> preguntasDTO = bloqueActual.getRespuestas().stream()
                    .sorted(Comparator.comparingInt(RespuestaCandidato::getOrden))
                    .map(r -> {
                        Pregunta p = preguntasPorId.get(r.getIdPregunta());
                        List<CuestionarioEstadoResponse.OpcionBloqueDTO> opcionesDTO = p != null
                                ? p.getOpciones().stream()
                                        .sorted(Comparator.comparingInt(OpcionRespuesta::getOrden))
                                        .map(o -> new CuestionarioEstadoResponse.OpcionBloqueDTO(
                                                o.getId(), o.getOrden(), o.getTexto()))
                                        .toList()
                                : List.of();
                        return new CuestionarioEstadoResponse.PreguntaBloqueDTO(
                                r.getIdPregunta(),
                                r.getOrden(),
                                p != null ? p.getNombre() : "",
                                p != null ? p.getEnunciado() : "",
                                p != null ? p.getDescripcion() : "",
                                opcionesDTO
                        );
                    })
                    .toList();

            bloqueDTO = new CuestionarioEstadoResponse.BloqueDTO(
                    bloqueActual.getId(),
                    bloqueActual.getNumero(),
                    preguntasDTO
            );
        }

        return new CuestionarioEstadoResponse(
                c.getId(),
                c.getEstado().name(),
                state.puedeContinuar(),
                state.mensajeParaCandidato(c),
                c.getEstado() == EstadoCuestionario.ACTIVO ? instrucciones : null,
                perfil.getNombre(),
                perfil.getEmpresa() != null ? perfil.getEmpresa().getNombre() : "",
                c.getTiempoMaximo(),
                tiempoRestanteSegundos,
                c.getCantidadAccesos() != null ? c.getCantidadAccesos() : 0,
                maxAccesos,
                c.getFechaInicio(),
                c.getFechaFin(),
                numeroBloqueActual,
                totalBloques,
                porcentajeAvance,
                esUltimoBloque,
                bloqueDTO
        );
    }

    private long calcularTiempoRestanteSegundos(Cuestionario c, LocalDateTime ahora) {
        if (c.getTiempoMaximo() == null) {
            return 0L;
        }
        if (c.getEstado() == EstadoCuestionario.ACTIVO || c.getFechaInicio() == null) {
            return (long) c.getTiempoMaximo() * 60L;
        }
        if (c.getEstado() != EstadoCuestionario.EN_PROCESO) {
            return 0L;
        }
        long totalSegundos = (long) c.getTiempoMaximo() * 60L;
        long transcurridos = Duration.between(c.getFechaInicio(), ahora).getSeconds();
        return Math.max(0L, totalSegundos - transcurridos);
    }

    private void cerrarPorVencimiento(Cuestionario cuestionario, EstadoCuestionario nuevoEstado, LocalDateTime ahora) {
        cuestionario.setEstado(nuevoEstado);
        cuestionario.setFechaFin(ahora);
        cuestionarioDAO.actualizar(cuestionario);
    }

    private Optional<BloqueCuestionario> buscarPrimerBloquePendiente(List<BloqueCuestionario> bloques) {
        return bloques.stream()
                .sorted(Comparator.comparingInt(BloqueCuestionario::getNumero))
                .filter(b -> !b.estaCompletado())
                .findFirst();
    }

    private Cuestionario buscarCuestionario(Long idCuestionario) {
        return cuestionarioDAO.buscarPorId(idCuestionario)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el cuestionario con id " + idCuestionario));
    }

    private Perfil obtenerPerfilDeCuestionario(Cuestionario cuestionario) {
        Evaluacion evaluacion = evaluacionDAO.buscarPorId(cuestionario.getIdEvaluacion())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la evaluación asociada al cuestionario"));
        return perfilDAO.buscarPorId(evaluacion.getIdPerfil())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el puesto asociado a la evaluación"));
    }

    private int obtenerParametroEntero(String parametro, int valorPorDefecto) {
        return configuracionDAO.buscarPorParametro(parametro)
                .map(ConfiguracionSistema::getValor)
                .map(v -> {
                    try {
                        return Integer.parseInt(v.trim());
                    } catch (NumberFormatException ex) {
                        return valorPorDefecto;
                    }
                })
                .orElse(valorPorDefecto);
    }

    private String obtenerParametroTexto(String parametro, String valorPorDefecto) {
        return configuracionDAO.buscarPorParametro(parametro)
                .map(ConfiguracionSistema::getValor)
                .filter(v -> !v.isBlank())
                .orElse(valorPorDefecto);
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
