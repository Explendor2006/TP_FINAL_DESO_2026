package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IAuditoriaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.Auditoria;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Implementación relacional con PostgreSQL/JdbcTemplate para {@link IAuditoriaDAO}.
 */
@Repository
public class AuditoriaDAORelacional implements IAuditoriaDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Auditoria> AUDITORIA_ROW_MAPPER = (rs, rowNum) -> {
        Auditoria a = new Auditoria();
        a.setId(rs.getLong("id_auditoria"));
        long idUsuario = rs.getLong("id_usuario");
        a.setIdUsuario(rs.wasNull() ? null : idUsuario);
        Timestamp ts = rs.getTimestamp("fecha_hora");
        a.setFechaHora(ts != null ? ts.toLocalDateTime() : null);
        a.setAccion(rs.getString("accion"));
        a.setEntidad(rs.getString("entidad"));
        a.setDetalle(rs.getString("detalle"));
        return a;
    };

    public AuditoriaDAORelacional(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean insertar(Auditoria auditoria) {
        String sql = """
                INSERT INTO auditoria (id_usuario, fecha_hora, accion, entidad, detalle)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id_auditoria
                """;
        LocalDateTime fechaHora = auditoria.getFechaHora() != null ? auditoria.getFechaHora() : LocalDateTime.now();
        Long idGenerado = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                auditoria.getIdUsuario(),
                Timestamp.valueOf(fechaHora),
                auditoria.getAccion(),
                auditoria.getEntidad(),
                auditoria.getDetalle()
        );
        auditoria.setId(idGenerado);
        auditoria.setFechaHora(fechaHora);
        return idGenerado != null;
    }

    @Override
    public List<Auditoria> buscarPorFiltros(Map<String, Object> filtros) {
        String entidad = filtros != null && filtros.get("entidad") != null
                ? filtros.get("entidad").toString().trim()
                : null;
        String accion = filtros != null && filtros.get("accion") != null
                ? filtros.get("accion").toString().trim()
                : null;
        Long idUsuario = filtros != null && filtros.get("idUsuario") instanceof Number num
                ? num.longValue()
                : null;

        StringBuilder sql = new StringBuilder("""
                SELECT id_auditoria, id_usuario, fecha_hora, accion, entidad, detalle
                FROM auditoria
                WHERE 1 = 1
                """);
        java.util.List<Object> params = new java.util.ArrayList<>();
        if (entidad != null && !entidad.isBlank()) {
            sql.append(" AND UPPER(entidad) = UPPER(?)");
            params.add(entidad);
        }
        if (accion != null && !accion.isBlank()) {
            sql.append(" AND UPPER(accion) = UPPER(?)");
            params.add(accion);
        }
        if (idUsuario != null) {
            sql.append(" AND id_usuario = ?");
            params.add(idUsuario);
        }
        sql.append(" ORDER BY fecha_hora DESC, id_auditoria DESC");

        return jdbcTemplate.query(sql.toString(), AUDITORIA_ROW_MAPPER, params.toArray());
    }
}
