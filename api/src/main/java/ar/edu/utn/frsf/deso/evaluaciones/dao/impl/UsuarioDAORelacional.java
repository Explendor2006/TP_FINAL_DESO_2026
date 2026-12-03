package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IUsuarioDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.Consultor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación relacional con PostgreSQL/JdbcTemplate para {@link IUsuarioDAO}.
 */
@Repository
public class UsuarioDAORelacional implements IUsuarioDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Consultor> CONSULTOR_ROW_MAPPER = (rs, rowNum) -> {
        Consultor c = new Consultor();
        c.setId(rs.getLong("id_usuario"));
        c.setUsuario(rs.getString("nombre_usuario"));
        c.setPasswordHash(rs.getString("password_hash"));
        c.setNombre(rs.getString("nombre"));
        c.setApellido(rs.getString("apellido"));
        c.setEmail(rs.getString("email"));
        c.setActivo(rs.getBoolean("activo"));
        c.setLegajo(rs.getString("legajo"));
        c.setArea(rs.getString("area"));
        return c;
    };

    public UsuarioDAORelacional(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Consultor> buscarConsultorPorUsuario(String nombreUsuario) {
        String sql = """
                SELECT u.id_usuario, u.nombre_usuario, u.password_hash, u.nombre, u.apellido, u.email, u.activo,
                       c.legajo, c.area
                FROM usuario u
                INNER JOIN consultor c ON c.id_usuario = u.id_usuario
                WHERE UPPER(u.nombre_usuario) = UPPER(?)
                  AND u.activo = TRUE
                """;
        List<Consultor> resultados = jdbcTemplate.query(sql, CONSULTOR_ROW_MAPPER, nombreUsuario);
        return resultados.stream().findFirst();
    }
}
