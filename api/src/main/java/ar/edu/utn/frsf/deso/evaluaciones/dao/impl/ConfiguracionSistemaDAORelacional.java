package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IConfiguracionSistemaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.ConfiguracionSistema;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Implementación relacional con PostgreSQL/JdbcTemplate para {@link IConfiguracionSistemaDAO}.
 */
@Repository
public class ConfiguracionSistemaDAORelacional implements IConfiguracionSistemaDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<ConfiguracionSistema> CONFIG_ROW_MAPPER = (rs, rowNum) -> {
        ConfiguracionSistema cfg = new ConfiguracionSistema();
        cfg.setId(rs.getLong("id_configuracion"));
        cfg.setParametro(rs.getString("parametro"));
        cfg.setValor(rs.getString("valor"));
        cfg.setDescripcion(rs.getString("descripcion"));
        return cfg;
    };

    public ConfiguracionSistemaDAORelacional(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<ConfiguracionSistema> buscarPorParametro(String parametro) {
        String sql = """
                SELECT id_configuracion, parametro, valor, descripcion
                FROM configuracion_sistema
                WHERE UPPER(parametro) = UPPER(?)
                """;
        return jdbcTemplate.query(sql, CONFIG_ROW_MAPPER, parametro).stream().findFirst();
    }
}
