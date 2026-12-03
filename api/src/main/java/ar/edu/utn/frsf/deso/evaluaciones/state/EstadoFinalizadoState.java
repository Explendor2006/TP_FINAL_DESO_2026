package ar.edu.utn.frsf.deso.evaluaciones.state;

import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Estado concreto terminal del patrón State para cuestionarios cerrados
 * ({@code COMPLETO}, {@code INCOMPLETO} o {@code SIN_CONTESTAR}).
 */
public class EstadoFinalizadoState implements EstadoCuestionarioState {

    private final EstadoCuestionario tipo;

    public EstadoFinalizadoState(EstadoCuestionario tipo) {
        this.tipo = tipo;
    }

    @Override
    public EstadoCuestionario getTipo() {
        return tipo;
    }

    @Override
    public boolean puedeContinuar() {
        return false;
    }

    @Override
    public Optional<EstadoCuestionario> verificarVencimiento(Cuestionario cuestionario,
                                                             LocalDateTime ahora,
                                                             int tiempoMaximoActivoHoras,
                                                             int cantidadMaximaAccesos,
                                                             boolean verificarLimiteAccesos) {
        return Optional.empty();
    }

    @Override
    public void iniciar(Cuestionario cuestionario, LocalDateTime ahora) {
        throw new BusinessException("El cuestionario ya se encuentra cerrado en estado " + tipo.name());
    }

    @Override
    public void registrarReingreso(Cuestionario cuestionario, LocalDateTime ahora) {
        // No se modifica un cuestionario ya cerrado.
    }

    @Override
    public void validarPermiteResponder(Cuestionario cuestionario) {
        throw new BusinessException("El cuestionario ya finalizó en estado " + tipo.name() + " y no admite nuevas respuestas");
    }

    @Override
    public void finalizar(Cuestionario cuestionario, LocalDateTime ahora) {
        throw new BusinessException("El cuestionario ya se encuentra en estado " + tipo.name());
    }

    @Override
    public String mensajeParaCandidato(Cuestionario cuestionario) {
        return switch (tipo) {
            case COMPLETO -> "El Cuestionario ha sido completado con éxito.";
            case INCOMPLETO -> "El cuestionario se marcó como INCOMPLETO por superar el tiempo máximo o la cantidad máxima de accesos permitidos.";
            case SIN_CONTESTAR -> "El cuestionario se marcó como SIN CONTESTAR por superar el tiempo máximo permitido para iniciarlo.";
            default -> "El cuestionario no se encuentra disponible.";
        };
    }
}
