package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.Pregunta;

import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO para acceso a datos de preguntas y sus opciones de respuesta.
 */
public interface IPreguntaDAO {

    boolean insertar(Pregunta pregunta);

    boolean actualizar(Pregunta pregunta);

    boolean bajaLogica(Long idPregunta);

    List<Pregunta> buscarPorFiltros(String competencia, String factor, String nombre);

    Optional<Pregunta> buscarPorId(Long idPregunta);

    Optional<Pregunta> buscarPorNombreYFactor(Long idFactor, String nombre);
}
