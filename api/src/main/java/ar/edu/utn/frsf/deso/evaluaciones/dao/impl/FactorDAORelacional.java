package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IFactorDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.Factor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Implementación relacional con PostgreSQL/JdbcTemplate para {@link IFactorDAO}.
 */
@Repository
public class FactorDAORelacional implements IFactorDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Factor> FACTOR_ROW_MAPPER = (rs, rowNum) -> {
        Factor f = new Factor();
        f.setId(rs.getLong("id_factor"));
        f.setIdCompetencia(rs.getLong("id_competencia"));
        f.setCodigo(rs.getString("codigo"));
        f.setNombre(rs.getString("nombre"));
        f.setDescripcion(rs.getString("descripcion"));
        f.setOrden(rs.getInt("orden"));
        f.setActivo(rs.getBoolean("activo"));
        return f;
    };

    public FactorDAORelacional(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean insertar(Factor f) {
        String sql = """
                INSERT INTO factor (id_competencia, codigo, nombre, descripcion, orden, activo)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id_factor
                """;
        Long idGenerado = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                f.getIdCompetencia(),
                f.getCodigo(),
                f.getNombre(),
                f.getDescripcion(),
                f.getOrden(),
                Boolean.TRUE.equals(f.getActivo())
        );
        f.setId(idGenerado);
        return idGenerado != null;
    }

    @Override
    public boolean actualizar(Factor f) {
        String sql = """
                UPDATE factor
                SET id_competencia = ?, nombre = ?, descripcion = ?, orden = ?, activo = ?
                WHERE id_factor = ?
                """;
        return jdbcTemplate.update(sql,
                f.getIdCompetencia(),
                f.getNombre(),
                f.getDescripcion(),
                f.getOrden(),
                Boolean.TRUE.equals(f.getActivo()),
                f.getId()) > 0;
    }

    @Override
    public List<Factor> buscarPorFiltros(String nombreCompetencia, String nombreFactor) {
        String compFiltro = (nombreCompetencia == null || nombreCompetencia.isBlank()) ? null : nombreCompetencia.trim();
        String factorFiltro = (nombreFactor == null || nombreFactor.isBlank()) ? null : nombreFactor.trim();
        StringBuilder sql = new StringBuilder("""
                SELECT f.id_factor, f.id_competencia, f.codigo, f.nombre, f.descripcion, f.orden, f.activo
                FROM factor f
                INNER JOIN competencia c ON c.id_competencia = f.id_competencia
                WHERE f.activo = TRUE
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
        sql.append(" ORDER BY f.nombre");
        return jdbcTemplate.query(sql.toString(), FACTOR_ROW_MAPPER, params.toArray());
    }

    @Override
    public List<Factor> buscarActivosPorCompetencia(Long idCompetencia) {
        String sql = """
                SELECT id_factor, id_competencia, codigo, nombre, descripcion, orden, activo
                FROM factor
                WHERE id_competencia = ? AND activo = TRUE
                ORDER BY orden
                """;
        return jdbcTemplate.query(sql, FACTOR_ROW_MAPPER, idCompetencia);
    }

    @Override
    public boolean existeOrden(Long idCompetencia, Integer orden) {
        String sql = """
                SELECT COUNT(*) FROM factor
                WHERE id_competencia = ? AND orden = ? AND activo = TRUE
                """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, idCompetencia, orden);
        return count != null && count > 0;
    }

    @Override
    public boolean existePorCodigo(String codigo) {
        String sql = "SELECT COUNT(*) FROM factor WHERE UPPER(codigo) = UPPER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, codigo);
        return count != null && count > 0;
    }

    @Override
    public boolean existePorNombre(String nombre) {
        String sql = "SELECT COUNT(*) FROM factor WHERE UPPER(nombre) = UPPER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, nombre);
        return count != null && count > 0;
    }
}
