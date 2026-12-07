package ar.edu.utn.frsf.deso.evaluaciones.strategy;

import ar.edu.utn.frsf.deso.evaluaciones.dto.CandidatoOrdenMeritoDTO;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Estrategia por defecto del patrón Strategy para CU 28:
 * ordena a los candidatos por puntaje total obtenido (descendente), separando
 * aprobados (orden de mérito), completos sin mínimos y resto agrupado por estado.
 */
@Component
public class OrdenMeritoPorPuntajeTotalStrategy implements EstrategiaOrdenMerito {

    public static final String CODIGO = "PUNTAJE_TOTAL";

    private static final Comparator<CandidatoOrdenMeritoDTO> COMPARADOR_PUNTAJE =
            Comparator.comparing((CandidatoOrdenMeritoDTO c) -> c.puntajeObtenido() != null ? c.puntajeObtenido() : -1.0)
                    .reversed()
                    .thenComparing(CandidatoOrdenMeritoDTO::apellido, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(CandidatoOrdenMeritoDTO::nombre, String.CASE_INSENSITIVE_ORDER);

    private static final Comparator<CandidatoOrdenMeritoDTO> COMPARADOR_OTROS =
            Comparator.comparingInt((CandidatoOrdenMeritoDTO c) -> prioridadEstado(c.estado()))
                    .thenComparing(CandidatoOrdenMeritoDTO::apellido, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(CandidatoOrdenMeritoDTO::nombre, String.CASE_INSENSITIVE_ORDER);

    @Override
    public String getCodigo() {
        return CODIGO;
    }

    @Override
    public String getDescripcion() {
        return "Puntaje total obtenido (descendente)";
    }

    @Override
    public ResultadoClasificacion clasificarYOrdenar(List<CandidatoOrdenMeritoDTO> candidatos) {
        return clasificarConComparador(candidatos, COMPARADOR_PUNTAJE, COMPARADOR_OTROS);
    }

    static ResultadoClasificacion clasificarConComparador(List<CandidatoOrdenMeritoDTO> candidatos,
                                                          Comparator<CandidatoOrdenMeritoDTO> comparadorCompletos,
                                                          Comparator<CandidatoOrdenMeritoDTO> comparadorOtros) {
        List<CandidatoOrdenMeritoDTO> aprobadosOrdenados = candidatos.stream()
                .filter(c -> EstadoCuestionario.COMPLETO.name().equals(c.estado()) && c.alcanzaMinimos())
                .sorted(comparadorCompletos)
                .toList();

        List<CandidatoOrdenMeritoDTO> ordenDeMerito = new ArrayList<>(aprobadosOrdenados.size());
        for (int i = 0; i < aprobadosOrdenados.size(); i++) {
            ordenDeMerito.add(aprobadosOrdenados.get(i).conPosicion(i + 1));
        }

        List<CandidatoOrdenMeritoDTO> completosSinMinimos = candidatos.stream()
                .filter(c -> EstadoCuestionario.COMPLETO.name().equals(c.estado()) && !c.alcanzaMinimos())
                .sorted(comparadorCompletos)
                .map(c -> c.conPosicion(null))
                .toList();

        List<CandidatoOrdenMeritoDTO> otrosEstados = candidatos.stream()
                .filter(c -> !EstadoCuestionario.COMPLETO.name().equals(c.estado()))
                .sorted(comparadorOtros)
                .map(c -> c.conPosicion(null))
                .toList();

        return new ResultadoClasificacion(ordenDeMerito, completosSinMinimos, otrosEstados);
    }

    static int prioridadEstado(String estado) {
        if (EstadoCuestionario.EN_PROCESO.name().equals(estado)) return 1;
        if (EstadoCuestionario.ACTIVO.name().equals(estado)) return 2;
        if (EstadoCuestionario.INCOMPLETO.name().equals(estado)) return 3;
        if (EstadoCuestionario.SIN_CONTESTAR.name().equals(estado)) return 4;
        return 5;
    }
}
