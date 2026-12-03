package ar.edu.utn.frsf.deso.evaluaciones.strategy;

import ar.edu.utn.frsf.deso.evaluaciones.dto.CandidatoOrdenMeritoDTO;

import java.util.List;

/**
 * Contrato del patrón de diseño Strategy para clasificar y ordenar candidatos
 * en el reporte de Orden de Mérito (CU 28).
 */
public interface EstrategiaOrdenMerito {

    /**
     * Código identificador de la estrategia seleccionable por el cliente.
     */
    String getCodigo();

    /**
     * Descripción legible del criterio de ordenamiento.
     */
    String getDescripcion();

    /**
     * Clasifica y ordena los candidatos en los tres grupos definidos por CU 28:
     * orden de mérito (completos que alcanzan mínimos), completos que no alcanzan mínimos
     * y resto de candidatos agrupados por estado del cuestionario.
     *
     * @param candidatos lista completa de candidatos evaluados
     * @return resultado particionado y ordenado
     */
    ResultadoClasificacion clasificarYOrdenar(List<CandidatoOrdenMeritoDTO> candidatos);

    /**
     * Contenedor inmutable con los tres grupos del reporte de Orden de Mérito.
     */
    record ResultadoClasificacion(
            List<CandidatoOrdenMeritoDTO> ordenDeMerito,
            List<CandidatoOrdenMeritoDTO> completosSinMinimos,
            List<CandidatoOrdenMeritoDTO> otrosEstados
    ) {
    }
}
