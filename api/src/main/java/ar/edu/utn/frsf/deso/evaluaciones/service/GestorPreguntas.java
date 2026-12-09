package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.dao.ICompetenciaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IFactorDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IGrupoOpcionRespuestaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dao.IPreguntaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaPreguntaRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ModificarPreguntaRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.OpcionPreguntaResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.PonderacionOpcionRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.PreguntaResponse;
import ar.edu.utn.frsf.deso.evaluaciones.event.EntidadAuditadaEvent;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.exception.ResourceNotFoundException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Competencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.Factor;
import ar.edu.utn.frsf.deso.evaluaciones.model.GrupoOpcionRespuesta;
import ar.edu.utn.frsf.deso.evaluaciones.model.ItemOpcionRespuesta;
import ar.edu.utn.frsf.deso.evaluaciones.model.OpcionRespuesta;
import ar.edu.utn.frsf.deso.evaluaciones.model.Pregunta;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoPregunta;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Servicio de negocio para gestión, alta, modificación y baja lógica de preguntas (CU 20, 21, 22, 23).
 */
@Service
public class GestorPreguntas {

    private static final double PUNTAJE_TOTAL_REQUERIDO = 10.0;
    private static final double TOLERANCIA_DECIMAL = 1e-6;

    private final IPreguntaDAO preguntaDAO;
    private final IFactorDAO factorDAO;
    private final ICompetenciaDAO competenciaDAO;
    private final IGrupoOpcionRespuestaDAO grupoOpcionDAO;
    private final ApplicationEventPublisher eventPublisher;

    public GestorPreguntas(
            IPreguntaDAO preguntaDAO,
            IFactorDAO factorDAO,
            ICompetenciaDAO competenciaDAO,
            IGrupoOpcionRespuestaDAO grupoOpcionDAO,
            ApplicationEventPublisher eventPublisher) {
        this.preguntaDAO = preguntaDAO;
        this.factorDAO = factorDAO;
        this.competenciaDAO = competenciaDAO;
        this.grupoOpcionDAO = grupoOpcionDAO;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Busca preguntas activas filtrando por competencia, factor y/o nombre (CU 20).
     */
    public List<PreguntaResponse> buscarPreguntas(String competencia, String factor, String nombre) {
        List<Pregunta> preguntas = preguntaDAO.buscarPorFiltros(competencia, factor, nombre);
        Map<Long, Factor> factores = factorDAO.buscarPorFiltros(null, null).stream()
                .collect(Collectors.toMap(Factor::getId, Function.identity(), (a, b) -> a));
        Map<Long, Competencia> competencias = competenciaDAO.buscarActivas().stream()
                .collect(Collectors.toMap(Competencia::getId, Function.identity(), (a, b) -> a));
        Map<Long, GrupoOpcionRespuesta> grupos = grupoOpcionDAO.buscarPorNombre(null).stream()
                .collect(Collectors.toMap(GrupoOpcionRespuesta::getId, Function.identity(), (a, b) -> a));

        return preguntas.stream()
                .map(p -> {
                    Factor f = factores.get(p.getIdFactor());
                    Competencia c = f != null ? competencias.get(f.getIdCompetencia()) : null;
                    GrupoOpcionRespuesta g = p.getIdGrupoOpcion() != null ? grupos.get(p.getIdGrupoOpcion()) : null;
                    return toResponse(p, f, c, g);
                })
                .toList();
    }

    /**
     * Obtiene una pregunta por su identificador.
     */
    public PreguntaResponse obtenerPorId(Long id) {
        Pregunta pregunta = preguntaDAO.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pregunta no encontrada"));
        Factor factor = buscarFactorPorId(pregunta.getIdFactor());
        Competencia competencia = competenciaDAO.buscarPorId(factor.getIdCompetencia()).orElse(null);
        GrupoOpcionRespuesta grupo = pregunta.getIdGrupoOpcion() != null
                ? grupoOpcionDAO.buscarPorId(pregunta.getIdGrupoOpcion()).orElse(null)
                : null;
        return toResponse(pregunta, factor, competencia, grupo);
    }

    /**
     * Da de alta una nueva pregunta validando factor, grupo de opciones, unicidad y suma de ponderaciones = 10 (CU 21).
     */
    public PreguntaResponse altaPregunta(AltaPreguntaRequest request) {
        Factor factor = buscarFactorPorId(request.idFactor());
        Competencia competencia = competenciaDAO.buscarPorId(factor.getIdCompetencia()).orElse(null);
        GrupoOpcionRespuesta grupo = buscarGrupoActivo(request.idGrupoOpcion());

        String nombreNorm = normalizarMayusculas(request.nombre());
        String enunciadoNorm = normalizarMayusculas(request.enunciado());
        String descripcionNorm = normalizarOpcional(request.descripcion());

        validarUnicidadPregunta(factor.getId(), nombreNorm, enunciadoNorm, null);
        List<OpcionRespuesta> opciones = construirOpcionesValidadas(grupo, request.ponderaciones());

        Pregunta pregunta = new Pregunta();
        pregunta.setIdFactor(factor.getId());
        pregunta.setIdGrupoOpcion(grupo.getId());
        pregunta.setNombre(nombreNorm);
        pregunta.setEnunciado(enunciadoNorm);
        pregunta.setDescripcion(descripcionNorm);
        pregunta.setTipo(request.tipo() != null ? request.tipo() : TipoPregunta.SINGLE_CHOICE);
        pregunta.setActiva(true);
        pregunta.setOpciones(opciones);

        preguntaDAO.insertar(pregunta);
        return toResponse(pregunta, factor, competencia, grupo);
    }

    /**
     * Modifica una pregunta activa manteniendo su competencia y factor originales (CU 22).
     */
    public PreguntaResponse modificarPregunta(Long idPregunta, ModificarPreguntaRequest request) {
        Pregunta existente = preguntaDAO.buscarPorId(idPregunta)
                .orElseThrow(() -> new ResourceNotFoundException("Pregunta no encontrada"));
        if (!existente.esActiva()) {
            throw new BusinessException("No se puede modificar una pregunta dada de baja");
        }

        Factor factor = buscarFactorPorId(existente.getIdFactor());
        Competencia competencia = competenciaDAO.buscarPorId(factor.getIdCompetencia()).orElse(null);
        GrupoOpcionRespuesta grupo = buscarGrupoActivo(request.idGrupoOpcion());

        String nombreNorm = normalizarMayusculas(request.nombre());
        String enunciadoNorm = normalizarMayusculas(request.enunciado());
        String descripcionNorm = normalizarOpcional(request.descripcion());

        validarUnicidadPregunta(factor.getId(), nombreNorm, enunciadoNorm, idPregunta);
        List<OpcionRespuesta> opciones = construirOpcionesValidadas(grupo, request.ponderaciones());

        existente.setIdGrupoOpcion(grupo.getId());
        existente.setNombre(nombreNorm);
        existente.setEnunciado(enunciadoNorm);
        existente.setDescripcion(descripcionNorm);
        existente.setTipo(request.tipo() != null ? request.tipo() : existente.getTipo());
        existente.setOpciones(opciones);

        preguntaDAO.actualizar(existente);
        return toResponse(existente, factor, competencia, grupo);
    }

    /**
     * Da de baja lógica una pregunta activa y publica un evento de auditoría (CU 23).
     */
    public void bajaPregunta(Long idPregunta, Long idUsuario) {
        Pregunta existente = preguntaDAO.buscarPorId(idPregunta)
                .orElseThrow(() -> new ResourceNotFoundException("Pregunta no encontrada"));
        if (!existente.esActiva()) {
            throw new BusinessException("La pregunta ya se encuentra dada de baja");
        }

        boolean eliminada = preguntaDAO.bajaLogica(idPregunta);
        if (!eliminada) {
            throw new BusinessException("No se pudo dar de baja la pregunta");
        }

        eventPublisher.publishEvent(new EntidadAuditadaEvent(
                idUsuario,
                "BAJA",
                "PREGUNTA",
                "Baja lógica de pregunta ID=" + idPregunta + " (" + existente.getNombre() + ")"
        ));
    }

    private Factor buscarFactorPorId(Long idFactor) {
        return factorDAO.buscarPorFiltros(null, null).stream()
                .filter(f -> f.getId().equals(idFactor))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Factor no encontrado o inactivo"));
    }

    private GrupoOpcionRespuesta buscarGrupoActivo(Long idGrupo) {
        GrupoOpcionRespuesta grupo = grupoOpcionDAO.buscarPorId(idGrupo)
                .orElseThrow(() -> new ResourceNotFoundException("Grupo de opciones de respuesta no encontrado"));
        if (!Boolean.TRUE.equals(grupo.getActivo())) {
            throw new BusinessException("El grupo de opciones de respuesta seleccionado no está activo");
        }
        if (grupo.getItems().isEmpty()) {
            throw new BusinessException("El grupo de opciones de respuesta seleccionado no tiene ítems definidos");
        }
        return grupo;
    }

    private void validarUnicidadPregunta(Long idFactor, String nombreNorm, String enunciadoNorm, Long idExcluir) {
        preguntaDAO.buscarPorNombreYFactor(idFactor, nombreNorm)
                .filter(p -> idExcluir == null || !p.getId().equals(idExcluir))
                .ifPresent(p -> {
                    throw new BusinessException(
                            "Ya existe una pregunta activa con el nombre '" + nombreNorm + "' para este factor");
                });

        boolean enunciadoDuplicado = preguntaDAO.buscarPorFiltros(null, null, null).stream()
                .filter(p -> p.getIdFactor().equals(idFactor))
                .filter(p -> idExcluir == null || !p.getId().equals(idExcluir))
                .anyMatch(p -> normalizarMayusculas(p.getEnunciado()).equals(enunciadoNorm));
        if (enunciadoDuplicado) {
            throw new BusinessException("Ya existe una pregunta activa con el mismo enunciado para este factor");
        }
    }

    private List<OpcionRespuesta> construirOpcionesValidadas(
            GrupoOpcionRespuesta grupo,
            List<PonderacionOpcionRequest> ponderaciones) {

        List<ItemOpcionRespuesta> items = grupo.getItems().stream()
                .sorted(Comparator.comparing(ItemOpcionRespuesta::getOrden))
                .toList();

        if (ponderaciones.size() != items.size()) {
            throw new BusinessException(
                    "La cantidad de ponderaciones (" + ponderaciones.size()
                            + ") debe coincidir con la cantidad de ítems del grupo (" + items.size() + ")");
        }

        Map<Integer, Double> puntajePorOrden = ponderaciones.stream()
                .collect(Collectors.toMap(
                        PonderacionOpcionRequest::orden,
                        PonderacionOpcionRequest::puntaje,
                        (a, b) -> {
                            throw new BusinessException("Existen órdenes duplicados en las ponderaciones");
                        }
                ));

        double suma = 0.0;
        for (ItemOpcionRespuesta item : items) {
            Double puntaje = puntajePorOrden.get(item.getOrden());
            if (puntaje == null) {
                throw new BusinessException("Falta la ponderación para la opción de orden " + item.getOrden());
            }
            if (puntaje < 0.0 || puntaje > PUNTAJE_TOTAL_REQUERIDO) {
                throw new BusinessException("Todas las ponderaciones deben estar entre 0 y 10");
            }
            suma += puntaje;
        }

        if (Math.abs(suma - PUNTAJE_TOTAL_REQUERIDO) > TOLERANCIA_DECIMAL) {
            throw new BusinessException(
                    String.format(Locale.US, "Las ponderaciones deben sumar exactamente 10 puntos (suma actual: %.2f)", suma));
        }

        return items.stream()
                .map(item -> {
                    OpcionRespuesta opcion = new OpcionRespuesta();
                    opcion.setOrden(item.getOrden());
                    opcion.setTexto(item.getDescripcion());
                    opcion.setPuntaje(puntajePorOrden.get(item.getOrden()));
                    return opcion;
                })
                .toList();
    }

    private PreguntaResponse toResponse(
            Pregunta p,
            Factor factor,
            Competencia competencia,
            GrupoOpcionRespuesta grupo) {
        List<OpcionPreguntaResponse> opciones = p.getOpciones().stream()
                .sorted(Comparator.comparing(OpcionRespuesta::getOrden))
                .map(o -> new OpcionPreguntaResponse(o.getId(), o.getOrden(), o.getTexto(), o.getPuntaje()))
                .toList();
        return new PreguntaResponse(
                p.getId(),
                p.getIdFactor(),
                factor != null ? factor.getNombre() : null,
                factor != null ? factor.getIdCompetencia() : null,
                competencia != null ? competencia.getNombre() : null,
                p.getIdGrupoOpcion(),
                grupo != null ? grupo.getNombre() : null,
                p.getNombre(),
                p.getEnunciado(),
                p.getDescripcion(),
                p.getTipo(),
                p.getActiva(),
                opciones
        );
    }

    private String normalizarMayusculas(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizarOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim().toUpperCase(Locale.ROOT);
    }
}
