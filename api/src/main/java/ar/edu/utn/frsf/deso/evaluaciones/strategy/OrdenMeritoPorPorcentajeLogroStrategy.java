package ar.edu.utn.frsf.deso.evaluaciones.strategy;

import ar.edu.utn.frsf.deso.evaluaciones.dto.CandidatoOrdenMeritoDTO;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Estrategia alternativa del patrón Strategy para CU 28:
 * ordena a los candidatos por porcentaje promedio de logro respecto de los mínimos requeridos.
 */
@Component
public class OrdenMeritoPorPorcentajeLogroStrategy implements EstrategiaOrdenMerito {

    public static final String CODIGO = "PORCENTAJE_LOGRO";

    private static final Comparator<CandidatoOrdenMeritoDTO> COMPARADOR_LOGRO =
            Comparator.comparing((CandidatoOrdenMeritoDTO c) ->
                            c.porcentajeLogroPromedio() != null ? c.porcentajeLogroPromedio() : -1.0)
                    .reversed()
                    .thenComparing((CandidatoOrdenMeritoDTO c) ->
                            c.puntajeObtenido() != null ? c.puntajeObtenido() : -1.0, Comparator.reverseOrder())
                    .thenComparing(CandidatoOrdenMeritoDTO::apellido, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(CandidatoOrdenMeritoDTO::nombre, String.CASE_INSENSITIVE_ORDER);

    private static final Comparator<CandidatoOrdenMeritoDTO> COMPARADOR_OTROS =
            Comparator.comparingInt((CandidatoOrdenMeritoDTO c) ->
                            OrdenMeritoPorPuntajeTotalStrategy.prioridadEstado(c.estado()))
                    .thenComparing(CandidatoOrdenMeritoDTO::apellido, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(CandidatoOrdenMeritoDTO::nombre, String.CASE_INSENSITIVE_ORDER);

    @Override
    public String getCodigo() {
        return CODIGO;
    }

    @Override
    public String getDescripcion() {
        return "Porcentaje promedio de logro sobre mínimos requeridos (descendente)";
    }

    @Override
    public ResultadoClasificacion clasificarYOrdenar(List<CandidatoOrdenMeritoDTO> candidatos) {
        return OrdenMeritoPorPuntajeTotalStrategy.clasificarConComparador(
                candidatos, COMPARADOR_LOGRO, COMPARADOR_OTROS);
    }
}
