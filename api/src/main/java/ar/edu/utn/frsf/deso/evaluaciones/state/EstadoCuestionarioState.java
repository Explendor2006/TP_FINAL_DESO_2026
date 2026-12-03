package ar.edu.utn.frsf.deso.evaluaciones.state;

import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Contrato del patrón de diseño State para modelar el ciclo de vida y las
 * transiciones válidas de un {@link Cuestionario} (CU 26).
 */
public interface EstadoCuestionarioState {

    /**
     * Devuelve el enum de estado representado por esta implementación.
     */
    EstadoCuestionario getTipo();

    /**
     * Indica si el cuestionario puede todavía ser iniciado o continuado.
     */
    boolean puedeContinuar();

    /**
     * Evalúa si el cuestionario debe cambiar de estado por vencimiento de tiempo
     * o por haber superado la cantidad máxima de accesos al intentar ingresar.
     *
     * @param cuestionario            entidad cuestionario
     * @param ahora                   instante actual
     * @param tiempoMaximoActivoHoras límite en horas mientras está ACTIVO
     * @param cantidadMaximaAccesos   límite de accesos permitidos
     * @param verificarLimiteAccesos  indica si se debe validar el límite de accesos (en ingresos/reingresos)
     * @return nuevo estado de cierre si venció, o vacío si sigue vigente
     */
    Optional<EstadoCuestionario> verificarVencimiento(Cuestionario cuestionario,
                                                      LocalDateTime ahora,
                                                      int tiempoMaximoActivoHoras,
                                                      int cantidadMaximaAccesos,
                                                      boolean verificarLimiteAccesos);

    /**
     * Transiciona un cuestionario desde {@code ACTIVO} a {@code EN_PROCESO}.
     */
    void iniciar(Cuestionario cuestionario, LocalDateTime ahora);

    /**
     * Registra un reingreso de un candidato sobre un cuestionario en curso.
     */
    void registrarReingreso(Cuestionario cuestionario, LocalDateTime ahora);

    /**
     * Valida que el estado actual permita enviar respuestas de un bloque.
     */
    void validarPermiteResponder(Cuestionario cuestionario);

    /**
     * Transiciona el cuestionario a {@code COMPLETO} registrando su fecha de finalización.
     */
    void finalizar(Cuestionario cuestionario, LocalDateTime ahora);

    /**
     * Mensaje informativo legible para el candidato según el estado actual.
     */
    String mensajeParaCandidato(Cuestionario cuestionario);
}
