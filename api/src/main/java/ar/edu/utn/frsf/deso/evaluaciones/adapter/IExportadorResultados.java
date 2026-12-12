package ar.edu.utn.frsf.deso.evaluaciones.adapter;

import ar.edu.utn.frsf.deso.evaluaciones.dto.CandidatoClaveDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Interfaz del patrón Adapter para la exportación del listado de candidatos con claves
 * a formato Excel (CU 25).
 */
public interface IExportadorResultados {

    /**
     * Genera el contenido binario de un archivo Excel con los candidatos y sus claves de ingreso.
     *
     * @param nombreFuncion nombre del puesto o función evaluada
     * @param candidatos    listado de candidatos con clave generada
     * @return contenido en bytes listo para descargar
     */
    byte[] exportarExcel(String nombreFuncion, List<CandidatoClaveDTO> candidatos);

    /**
     * Construye el nombre de archivo sugerido según la especificación de CU 25:
     * {@code aaaa-mm-dd-hh-mm-NombreFuncion.xls}.
     *
     * @param nombreFuncion nombre del puesto o función
     * @param fecha         fecha y hora de generación
     * @return nombre de archivo sanitizado
     */
    String generarNombreArchivo(String nombreFuncion, LocalDateTime fecha);
}
