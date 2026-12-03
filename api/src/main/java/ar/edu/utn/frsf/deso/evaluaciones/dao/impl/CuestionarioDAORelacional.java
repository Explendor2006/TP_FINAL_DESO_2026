package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.ICuestionarioDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementación relacional con PostgreSQL/JdbcTemplate para {@link ICuestionarioDAO}.
 */
@Repository
public class CuestionarioDAORelacional implements ICuestionarioDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Cuestionario> CUESTIONARIO_ROW_MAPPER = (rs, rowNum) -> {
        Cuestionario c = new Cuestionario();
        c.setId(rs.getLong("id_cuestionario"));
        c.setIdEvaluacion(rs.getLong("id_evaluacion"));
        c.setIdCandidato(rs.getLong("id_candidato"));
        c.setIdConsultor(rs.getLong("id_consultor"));
        c.setFechaCreacion(toLocalDateTime(rs.getTimestamp("fecha_creacion")));
        c.setFechaInicio(toLocalDateTime(rs.getTimestamp("fecha_inicio")));
        c.setFechaFin(toLocalDateTime(rs.getTimestamp("fecha_fin")));
        c.setEstado(EstadoCuestionario.valueOf(rs.getString("estado")));
        c.setClaveIngreso(rs.getString("clave_ingreso"));
        c.setCantidadPreguntasPorFactor(rs.getInt("cant_preguntas_por_factor"));
        c.setCantidadPreguntasPorBloque(rs.getInt("cant_preguntas_por_bloque"));
        c.setTiempoMaximo(rs.getInt("tiempo_maximo"));
        c.setCantidadAccesos(rs.getInt("cantidad_accesos"));
        c.setFechaUltimoAcceso(toLocalDateTime(rs.getTimestamp("fecha_ultimo_acceso")));
        return c;
    };

    public CuestionarioDAORelacional(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean insertar(Cuestionario c) {
        String sql = """
                INSERT INTO cuestionario (id_evaluacion, id_candidato, id_consultor, fecha_creacion,
                                          estado, clave_ingreso, cant_preguntas_por_factor,
                                          cant_preguntas_por_bloque, tiempo_maximo, cantidad_accesos)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        return jdbcTemplate.update(sql,
                c.getIdEvaluacion(),
                c.getIdCandidato(),
                c.getIdConsultor(),
                Timestamp.valueOf(c.getFechaCreacion() != null ? c.getFechaCreacion() : LocalDateTime.now()),
                c.getEstado().name(),
                c.getClaveIngreso(),
                c.getCantidadPreguntasPorFactor(),
                c.getCantidadPreguntasPorBloque(),
                c.getTiempoMaximo(),
                c.getCantidadAccesos() != null ? c.getCantidadAccesos() : 0) > 0;
    }

    @Override
    public boolean actualizar(Cuestionario c) {
        String sql = """
                UPDATE cuestionario
                SET fecha_inicio = ?, fecha_fin = ?, estado = ?, cantidad_accesos = ?, fecha_ultimo_acceso = ?
                WHERE id_cuestionario = ?
                """;
        return jdbcTemplate.update(sql,
                toTimestamp(c.getFechaInicio()),
                toTimestamp(c.getFechaFin()),
                c.getEstado().name(),
                c.getCantidadAccesos(),
                toTimestamp(c.getFechaUltimoAcceso()),
                c.getId()) > 0;
    }

    @Override
    public Optional<Cuestionario> buscarActivoPorCandidato(Long idCandidato) {
        String sql = """
                SELECT id_cuestionario, id_evaluacion, id_candidato, id_consultor, fecha_creacion,
                       fecha_inicio, fecha_fin, estado, clave_ingreso, cant_preguntas_por_factor,
                       cant_preguntas_por_bloque, tiempo_maximo, cantidad_accesos, fecha_ultimo_acceso
                FROM cuestionario
                WHERE id_candidato = ?
                  AND estado IN ('ACTIVO', 'EN_PROCESO')
                ORDER BY fecha_creacion DESC
                LIMIT 1
                """;
        List<Cuestionario> resultados = jdbcTemplate.query(sql, CUESTIONARIO_ROW_MAPPER, idCandidato);
        return resultados.stream().findFirst();
    }

    @Override
    public List<Cuestionario> buscarPorEvaluacion(Long idEvaluacion) {
        String sql = """
                SELECT id_cuestionario, id_evaluacion, id_candidato, id_consultor, fecha_creacion,
                       fecha_inicio, fecha_fin, estado, clave_ingreso, cant_preguntas_por_factor,
                       cant_preguntas_por_bloque, tiempo_maximo, cantidad_accesos, fecha_ultimo_acceso
                FROM cuestionario
                WHERE id_evaluacion = ?
                ORDER BY id_cuestionario
                """;
        return jdbcTemplate.query(sql, CUESTIONARIO_ROW_MAPPER, idEvaluacion);
    }

    private static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts != null ? ts.toLocalDateTime() : null;
    }

    private static Timestamp toTimestamp(LocalDateTime dt) {
        return dt != null ? Timestamp.valueOf(dt) : null;
    }
}
