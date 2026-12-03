package ar.edu.utn.frsf.deso.evaluaciones.state;

import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

/**
 * Fábrica que resuelve la instancia de {@link EstadoCuestionarioState}
 * correspondiente a cada valor de {@link EstadoCuestionario}.
 */
@Component
public class EstadoCuestionarioStateFactory {

    private final Map<EstadoCuestionario, EstadoCuestionarioState> estados;

    public EstadoCuestionarioStateFactory() {
        estados = new EnumMap<>(EstadoCuestionario.class);
        estados.put(EstadoCuestionario.ACTIVO, new EstadoActivoState());
        estados.put(EstadoCuestionario.EN_PROCESO, new EstadoEnProcesoState());
        estados.put(EstadoCuestionario.COMPLETO, new EstadoFinalizadoState(EstadoCuestionario.COMPLETO));
        estados.put(EstadoCuestionario.INCOMPLETO, new EstadoFinalizadoState(EstadoCuestionario.INCOMPLETO));
        estados.put(EstadoCuestionario.SIN_CONTESTAR, new EstadoFinalizadoState(EstadoCuestionario.SIN_CONTESTAR));
    }

    public EstadoCuestionarioState obtener(EstadoCuestionario estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado del cuestionario no puede ser nulo");
        }
        return estados.get(estado);
    }
}
