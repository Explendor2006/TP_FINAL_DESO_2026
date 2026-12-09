package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IPreguntaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.OpcionRespuesta;
import ar.edu.utn.frsf.deso.evaluaciones.model.Pregunta;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoPregunta;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementación relacional con PostgreSQL/JdbcTemplate para {@link IPreguntaDAO}.
 */
@Repository
public class PreguntaDAORelacional implements IPreguntaDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Pregunta> PREGUNTA_ROW_MAPPER = (rs, rowNum) -> {
        Pregunta p = new Pregunta();
        p.setId(rs.getLong("id_pregunta"));
        p.setIdFactor(rs.getLong("id_factor"));
        long idGrupo = rs.getLong("id_grupo_opcion");
        p.setIdGrupoOpcion(rs.wasNull() ? null : idGrupo);
        p.setNombre(rs.getString("nombre"));
        p.setEnunciado(rs.getString("enunciado"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setTipo(TipoPregunta.valueOf(rs.getString("tipo")));
        p.setActiva(rs.getBoolean("activa"));
        return p;
    };

    private static final RowMapper<OpcionRespuesta> OPCION_ROW_MAPPER = (rs, rowNum) -> {
        OpcionRespuesta o = new OpcionRespuesta();
        o.setId(rs.getLong("id_opcion"));
        o.setIdPregunta(rs.getLong("id_pregunta"));
        o.setTexto(rs.getString("texto"));
        o.setPuntaje(rs.getDouble("puntaje"));
        o.setOrden(rs.getInt("orden"));
        return o;
    };

    public PreguntaDAORelacional(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public boolean insertar(Pregunta pregunta) {
        String sql = """
                INSERT INTO pregunta (id_factor, id_grupo_opcion, nombre, enunciado, descripcion, tipo, activa)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id_pregunta
                """;
        String tipo = pregunta.getTipo() != null ? pregunta.getTipo().name() : TipoPregunta.SINGLE_CHOICE.name();
        Long idGenerado = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                pregunta.getIdFactor(),
                pregunta.getIdGrupoOpcion(),
                pregunta.getNombre(),
                pregunta.getEnunciado(),
                pregunta.getDescripcion(),
                tipo,
                pregunta.getActiva() == null || Boolean.TRUE.equals(pregunta.getActiva())
        );
        if (idGenerado == null) {
            return false;
        }
        pregunta.setId(idGenerado);
        insertarOpciones(idGenerado, pregunta.getOpciones());
        return true;
    }

    @Override
    @Transactional
    public boolean actualizar(Pregunta pregunta) {
        String sql = """
                UPDATE pregunta
                SET id_grupo_opcion = ?, nombre = ?, enunciado = ?, descripcion = ?, tipo = ?, activa = ?
                WHERE id_pregunta = ?
                """;
        String tipo = pregunta.getTipo() != null ? pregunta.getTipo().name() : TipoPregunta.SINGLE_CHOICE.name();
        int actualizados = jdbcTemplate.update(
                sql,
                pregunta.getIdGrupoOpcion(),
                pregunta.getNombre(),
                pregunta.getEnunciado(),
                pregunta.getDescripcion(),
                tipo,
                Boolean.TRUE.equals(pregunta.getActiva()),
                pregunta.getId()
        );
        if (actualizados == 0) {
            return false;
        }
        sincronizarOpciones(pregunta.getId(), pregunta.getOpciones());
        return true;
    }

    @Override
    public boolean bajaLogica(Long idPregunta) {
        String sql = "UPDATE pregunta SET activa = FALSE WHERE id_pregunta = ? AND activa = TRUE";
        return jdbcTemplate.update(sql, idPregunta) > 0;
    }

    @Override
    public List<Pregunta> buscarPorFiltros(String competencia, String factor, String nombre) {
        String compFiltro = normalizarFiltro(competencia);
        String factorFiltro = normalizarFiltro(factor);
        String nombreFiltro = normalizarFiltro(nombre);
        StringBuilder sql = new StringBuilder("""
                SELECT p.id_pregunta, p.id_factor, p.id_grupo_opcion, p.nombre,
                       p.enunciado, p.descripcion, p.tipo, p.activa
                FROM pregunta p
                INNER JOIN factor f ON f.id_factor = p.id_factor
                INNER JOIN competencia c ON c.id_competencia = f.id_competencia
                WHERE p.activa = TRUE
                """);
        java.util.List<Object> params = new java.util.ArrayList<>();
        if (compFiltro != null) {
            sql.append(" AND UPPER(c.nombre) LIKE UPPER(CONCAT('%', ?, '%'))");
            params.add(compFiltro);
        }
        if (factorFiltro != null) {
            sql.append(" AND UPPER(f.nombre) LIKE UPPER(CONCAT('%', ?, '%'))");
            params.add(factorFiltro);
        }
        if (nombreFiltro != null) {
            sql.append(" AND UPPER(p.nombre) LIKE UPPER(CONCAT('%', ?, '%'))");
            params.add(nombreFiltro);
        }
        sql.append(" ORDER BY c.nombre, f.orden, p.nombre");

        List<Pregunta> preguntas = jdbcTemplate.query(sql.toString(), PREGUNTA_ROW_MAPPER, params.toArray());
        preguntas.forEach(p -> p.setOpciones(cargarOpciones(p.getId())));
        return preguntas;
    }

    @Override
    public Optional<Pregunta> buscarPorId(Long idPregunta) {
        String sql = """
                SELECT id_pregunta, id_factor, id_grupo_opcion, nombre,
                       enunciado, descripcion, tipo, activa
                FROM pregunta
                WHERE id_pregunta = ?
                """;
        List<Pregunta> resultados = jdbcTemplate.query(sql, PREGUNTA_ROW_MAPPER, idPregunta);
        if (resultados.isEmpty()) {
            return Optional.empty();
        }
        Pregunta pregunta = resultados.get(0);
        pregunta.setOpciones(cargarOpciones(pregunta.getId()));
        return Optional.of(pregunta);
    }

    @Override
    public Optional<Pregunta> buscarPorNombreYFactor(Long idFactor, String nombre) {
        String sql = """
                SELECT id_pregunta, id_factor, id_grupo_opcion, nombre,
                       enunciado, descripcion, tipo, activa
                FROM pregunta
                WHERE id_factor = ?
                  AND UPPER(nombre) = UPPER(?)
                  AND activa = TRUE
                """;
        List<Pregunta> resultados = jdbcTemplate.query(sql, PREGUNTA_ROW_MAPPER, idFactor, nombre);
        if (resultados.isEmpty()) {
            return Optional.empty();
        }
        Pregunta pregunta = resultados.get(0);
        pregunta.setOpciones(cargarOpciones(pregunta.getId()));
        return Optional.of(pregunta);
    }

    private void insertarOpciones(Long idPregunta, List<OpcionRespuesta> opciones) {
        String sql = """
                INSERT INTO opcion_respuesta (id_pregunta, texto, puntaje, orden)
                VALUES (?, ?, ?, ?)
                RETURNING id_opcion
                """;
        for (OpcionRespuesta opcion : opciones) {
            opcion.setIdPregunta(idPregunta);
            Long idOpcion = jdbcTemplate.queryForObject(
                    sql,
                    Long.class,
                    idPregunta,
                    opcion.getTexto(),
                    opcion.getPuntaje(),
                    opcion.getOrden()
            );
            opcion.setId(idOpcion);
        }
    }

    private void sincronizarOpciones(Long idPregunta, List<OpcionRespuesta> nuevasOpciones) {
        List<OpcionRespuesta> existentes = cargarOpciones(idPregunta);
        if (existentes.size() == nuevasOpciones.size()) {
            String updateSql = """
                    UPDATE opcion_respuesta
                    SET texto = ?, puntaje = ?, orden = ?
                    WHERE id_pregunta = ? AND orden = ?
                    """;
            for (OpcionRespuesta opcion : nuevasOpciones) {
                jdbcTemplate.update(
                        updateSql,
                        opcion.getTexto(),
                        opcion.getPuntaje(),
                        opcion.getOrden(),
                        idPregunta,
                        opcion.getOrden()
                );
            }
            return;
        }
        jdbcTemplate.update("DELETE FROM opcion_respuesta WHERE id_pregunta = ?", idPregunta);
        insertarOpciones(idPregunta, nuevasOpciones);
    }

    private List<OpcionRespuesta> cargarOpciones(Long idPregunta) {
        String sql = """
                SELECT id_opcion, id_pregunta, texto, puntaje, orden
                FROM opcion_respuesta
                WHERE id_pregunta = ?
                ORDER BY orden
                """;
        return jdbcTemplate.query(sql, OPCION_ROW_MAPPER, idPregunta);
    }

    private String normalizarFiltro(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
