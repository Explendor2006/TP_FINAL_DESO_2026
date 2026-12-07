package ar.edu.utn.frsf.deso.evaluaciones.dao;

import ar.edu.utn.frsf.deso.evaluaciones.model.BloqueCuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.Pregunta;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Contrato DAO para acceso a datos de cuestionarios, sus bloques, respuestas
 * y consultas de lectura del banco de preguntas para evaluación y ejecución.
 */
public interface ICuestionarioDAO {

    boolean insertar(Cuestionario cuestionario);

    boolean actualizar(Cuestionario cuestionario);

    Optional<Cuestionario> buscarPorId(Long idCuestionario);

    Optional<Cuestionario> buscarActivoPorCandidato(Long idCandidato);

    List<Cuestionario> buscarPorEvaluacion(Long idEvaluacion);

    /**
     * Persiste los bloques generados aleatoriamente junto con las preguntas asignadas a cada bloque.
     */
    boolean guardarBloques(Long idCuestionario, List<BloqueCuestionario> bloques);

    /**
     * Recupera los bloques y las respuestas (contestadas o pendientes) de un cuestionario ordenados por número.
     */
    List<BloqueCuestionario> buscarBloquesPorCuestionario(Long idCuestionario);

    /**
     * Actualiza las respuestas elegidas por el candidato y marca el bloque como completado.
     */
    boolean actualizarBloqueYRespuestas(BloqueCuestionario bloque);

    /**
     * Consulta preguntas activas (con sus opciones de respuesta) pertenecientes a un factor.
     */
    List<Pregunta> buscarPreguntasActivasPorFactor(Long idFactor);

    /**
     * Recupera preguntas (con sus opciones de respuesta) por sus identificadores.
     */
    List<Pregunta> buscarPreguntasPorIds(Collection<Long> idsPreguntas);
}
