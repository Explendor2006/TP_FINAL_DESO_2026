package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.ICompetenciaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.Competencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoCompetencia;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación relacional con PostgreSQL/JdbcTemplate para {@link ICompetenciaDAO}.
 */
@Repository
public class CompetenciaDAORelacional implements ICompetenciaDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Competencia> COMPETENCIA_ROW_MAPPER = (rs, rowNum) -> {
        Competencia c = new Competencia();
        c.setId(rs.getLong("id_competencia"));
        c.setCodigo(rs.getString("codigo"));
        c.setNombre(rs.getString("nombre"));
        c.setDescripcion(rs.getString("descripcion"));
        c.setTipo(TipoCompetencia.valueOf(rs.getString("tipo")));
        c.setActivo(rs.getBoolean("activo"));
        return c;
    };

    public CompetenciaDAORelacional(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean insertar(Competencia c) {
        String sql = """
                INSERT INTO competencia (codigo, nombre, descripcion, tipo, activo)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id_competencia
                """;
        Long idGenerado = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                c.getCodigo(),
                c.getNombre(),
                c.getDescripcion(),
                c.getTipo().name(),
                Boolean.TRUE.equals(c.getActivo())
        );
        c.setId(idGenerado);
        return idGenerado != null;
    }

    @Override
    public boolean actualizar(Competencia c) {
        String sql = """
                UPDATE competencia
                SET nombre = ?, descripcion = ?, tipo = ?, activo = ?
                WHERE id_competencia = ?
                """;
        return jdbcTemplate.update(sql,
                c.getNombre(),
                c.getDescripcion(),
                c.getTipo().name(),
                Boolean.TRUE.equals(c.getActivo()),
                c.getId()) > 0;
    }

    @Override
    public List<Competencia> buscarPorNombre(String nombre) {
        String filtro = (nombre == null || nombre.isBlank()) ? null : nombre.trim();
        StringBuilder sql = new StringBuilder("""
                SELECT id_competencia, codigo, nombre, descripcion, tipo, activo
                FROM competencia
                WHERE activo = TRUE
                """);
        if (filtro != null) {
            sql.append(" AND UPPER(nombre) LIKE UPPER(CONCAT('%', ?, '%')) ORDER BY nombre");
            return jdbcTemplate.query(sql.toString(), COMPETENCIA_ROW_MAPPER, filtro);
        }
        sql.append(" ORDER BY nombre");
        return jdbcTemplate.query(sql.toString(), COMPETENCIA_ROW_MAPPER);
    }

    @Override
    public List<Competencia> buscarActivas() {
        String sql = """
                SELECT id_competencia, codigo, nombre, descripcion, tipo, activo
                FROM competencia
                WHERE activo = TRUE
                ORDER BY nombre
                """;
        return jdbcTemplate.query(sql, COMPETENCIA_ROW_MAPPER);
    }

    @Override
    public Optional<Competencia> buscarPorId(Long id) {
        String sql = """
                SELECT id_competencia, codigo, nombre, descripcion, tipo, activo
                FROM competencia
                WHERE id_competencia = ?
                """;
        return jdbcTemplate.query(sql, COMPETENCIA_ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public boolean existePorCodigo(String codigo) {
        String sql = "SELECT COUNT(*) FROM competencia WHERE UPPER(codigo) = UPPER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, codigo);
        return count != null && count > 0;
    }

    @Override
    public boolean existePorNombre(String nombre) {
        String sql = "SELECT COUNT(*) FROM competencia WHERE UPPER(nombre) = UPPER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, nombre);
        return count != null && count > 0;
    }
}
