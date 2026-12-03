package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IEmpresaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.Empresa;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación relacional con PostgreSQL/JdbcTemplate para {@link IEmpresaDAO}.
 */
@Repository
public class EmpresaDAORelacional implements IEmpresaDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Empresa> EMPRESA_ROW_MAPPER = (rs, rowNum) ->
            new Empresa(rs.getLong("id_empresa"), rs.getString("nombre"));

    public EmpresaDAORelacional(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Empresa> listarTodas() {
        String sql = "SELECT id_empresa, nombre FROM empresa ORDER BY nombre";
        return jdbcTemplate.query(sql, EMPRESA_ROW_MAPPER);
    }

    @Override
    public Optional<Empresa> buscarPorId(Long id) {
        String sql = "SELECT id_empresa, nombre FROM empresa WHERE id_empresa = ?";
        return jdbcTemplate.query(sql, EMPRESA_ROW_MAPPER, id).stream().findFirst();
    }
}
