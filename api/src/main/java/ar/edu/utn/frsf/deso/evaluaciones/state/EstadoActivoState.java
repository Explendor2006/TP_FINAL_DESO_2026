package ar.edu.utn.frsf.deso.evaluaciones.state;

import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Estado concreto del patrón State para un cuestionario {@link EstadoCuestionario#ACTIVO}:
 * aún no iniciado por el candidato.
 */
public class EstadoActivoState implements EstadoCuestionarioState {

    @Override
    public EstadoCuestionario getTipo() {
        return EstadoCuestionario.ACTIVO;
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
        if (cuestionario.getFechaCreacion() != null) {
            long minutosTranscurridos = Duration.between(cuestionario.getFechaCreacion(), ahora).toMinutes();
            if (minutosTranscurridos >= (long) tiempoMaximoActivoHoras * 60L) {
                return Optional.of(EstadoCuestionario.SIN_CONTESTAR);
            }
        }
        return Optional.empty();
    }

    @Override
    public void iniciar(Cuestionario cuestionario, LocalDateTime ahora) {
        int accesos = cuestionario.getCantidadAccesos() != null ? cuestionario.getCantidadAccesos() : 0;
        cuestionario.setFechaInicio(ahora);
        cuestionario.setFechaUltimoAcceso(ahora);
        cuestionario.setCantidadAccesos(accesos + 1);
        cuestionario.setEstado(EstadoCuestionario.EN_PROCESO);
    }

    @Override
    public void registrarReingreso(Cuestionario cuestionario, LocalDateTime ahora) {
        // En estado ACTIVO el candidato visualiza instrucciones antes de iniciar;
        // el primer acceso se contabiliza al presionar "Aceptar".
    }

    @Override
    public void validarPermiteResponder(Cuestionario cuestionario) {
        throw new BusinessException("Debe leer y aceptar las instrucciones antes de responder el cuestionario");
    }

    @Override
    public void finalizar(Cuestionario cuestionario, LocalDateTime ahora) {
        throw new BusinessException("No se puede finalizar un cuestionario que aún no fue iniciado");
    }

    @Override
    public String mensajeParaCandidato(Cuestionario cuestionario) {
        return "Lea las instrucciones y presione Aceptar para comenzar el cuestionario.";
    }
}
