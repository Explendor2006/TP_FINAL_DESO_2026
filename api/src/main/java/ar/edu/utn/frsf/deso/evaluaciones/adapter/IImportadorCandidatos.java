package ar.edu.utn.frsf.deso.evaluaciones.adapter;

import ar.edu.utn.frsf.deso.evaluaciones.model.Candidato;

import java.io.InputStream;
import java.util.List;

/**
 * Interfaz objetivo del patrón Adapter para importar candidatos desde archivos externos (CU 06).
 */
public interface IImportadorCandidatos {

    List<Candidato> importarCSV(InputStream inputStream);
}
