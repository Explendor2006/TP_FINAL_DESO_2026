package ar.edu.utn.frsf.deso.evaluaciones.state;

import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Estado concreto del patrón State para un cuestionario {@link EstadoCuestionario#EN_PROCESO}:
 * ya iniciado, con bloques generados y tiempo corriendo desde {@code fechaInicio}.
 */
public class EstadoEnProcesoState implements EstadoCuestionarioState {

    @Override
    public EstadoCuestionario getTipo() {
        return EstadoCuestionario.EN_PROCESO;
    }

    @Override
    public boolean puedeContinuar() {
        return true;
    }

    @Override
    public Optional<EstadoCuestionario> verificarVencimiento(Cuestionario cuestionario,
                                                             LocalDateTime ahora,
                                                             int tiempoMaximoActivoHoras,
                                                             int cantidadMaximaAccesos,
                                                             boolean verificarLimiteAccesos) {
        int accesos = cuestionario.getCantidadAccesos() != null ? cuestionario.getCantidadAccesos() : 0;
        if (verificarLimiteAccesos && accesos >= cantidadMaximaAccesos) {
            return Optional.of(EstadoCuestionario.INCOMPLETO);
        }
        if (cuestionario.getFechaInicio() != null && cuestionario.getTiempoMaximo() != null) {
            long segundosTranscurridos = Duration.between(cuestionario.getFechaInicio(), ahora).getSeconds();
            if (segundosTranscurridos >= (long) cuestionario.getTiempoMaximo() * 60L) {
                return Optional.of(EstadoCuestionario.INCOMPLETO);
            }
        }
        return Optional.empty();
    }

    @Override
    public void iniciar(Cuestionario cuestionario, LocalDateTime ahora) {
        throw new BusinessException("El cuestionario ya se encuentra iniciado");
    }

    @Override
    public void registrarReingreso(Cuestionario cuestionario, LocalDateTime ahora) {
        int accesos = cuestionario.getCantidadAccesos() != null ? cuestionario.getCantidadAccesos() : 0;
        cuestionario.setCantidadAccesos(accesos + 1);
        cuestionario.setFechaUltimoAcceso(ahora);
    }

    @Override
    public void validarPermiteResponder(Cuestionario cuestionario) {
        // Estado válido para responder bloques.
    }

    @Override
    public void finalizar(Cuestionario cuestionario, LocalDateTime ahora) {
        cuestionario.setFechaFin(ahora);
        cuestionario.setEstado(EstadoCuestionario.COMPLETO);
    }

    @Override
    public String mensajeParaCandidato(Cuestionario cuestionario) {
        return "Cuestionario en progreso. Responda todas las preguntas del bloque actual para avanzar.";
    }
}
