package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IEvaluacionDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.Evaluacion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementación relacional con PostgreSQL/JdbcTemplate para {@link IEvaluacionDAO}.
 */
@Repository
public class EvaluacionDAORelacional implements IEvaluacionDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Evaluacion> EVALUACION_ROW_MAPPER = (rs, rowNum) -> {
        Evaluacion e = new Evaluacion();
        e.setId(rs.getLong("id_evaluacion"));
        e.setIdPerfil(rs.getLong("id_perfil"));
        e.setIdConsultor(rs.getLong("id_consultor"));
        e.setNroEvaluacion(rs.getString("nro_evaluacion"));
        Timestamp ts = rs.getTimestamp("fecha_creacion");
        e.setFechaCreacion(ts != null ? ts.toLocalDateTime() : null);
        return e;
    };

    public EvaluacionDAORelacional(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean insertar(Evaluacion evaluacion) {
        String sql = """
                INSERT INTO evaluacion (id_perfil, id_consultor, nro_evaluacion, fecha_creacion)
                VALUES (?, ?, ?, ?)
                RETURNING id_evaluacion
                """;
        LocalDateTime fechaCreacion = evaluacion.getFechaCreacion() != null
                ? evaluacion.getFechaCreacion()
                : LocalDateTime.now();
        Long id = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                evaluacion.getIdPerfil(),
                evaluacion.getIdConsultor(),
                evaluacion.getNroEvaluacion(),
                Timestamp.valueOf(fechaCreacion)
        );
        if (id == null) {
            return false;
        }
        evaluacion.setId(id);
        evaluacion.setFechaCreacion(fechaCreacion);
        return true;
    }

    @Override
    public Optional<Evaluacion> buscarPorId(Long id) {
        String sql = """
                SELECT id_evaluacion, id_perfil, id_consultor, nro_evaluacion, fecha_creacion
                FROM evaluacion
                WHERE id_evaluacion = ?
                """;
        return jdbcTemplate.query(sql, EVALUACION_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Evaluacion> buscarPorPerfil(Long idPerfil) {
        String sql = """
                SELECT id_evaluacion, id_perfil, id_consultor, nro_evaluacion, fecha_creacion
                FROM evaluacion
                WHERE id_perfil = ?
                ORDER BY fecha_creacion DESC, id_evaluacion DESC
                """;
        return jdbcTemplate.query(sql, EVALUACION_ROW_MAPPER, idPerfil);
    }
}
