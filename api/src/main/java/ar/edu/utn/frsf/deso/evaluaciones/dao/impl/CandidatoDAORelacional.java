package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.ICandidatoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.Candidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoDocumento;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

/**
 * Implementación relacional con PostgreSQL/JdbcTemplate para {@link ICandidatoDAO}.
 */
@Repository
public class CandidatoDAORelacional implements ICandidatoDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Candidato> CANDIDATO_ROW_MAPPER = (rs, rowNum) -> {
        Candidato c = new Candidato();
        c.setId(rs.getLong("id_candidato"));
        c.setNroCandidato(rs.getString("nro_candidato"));
        c.setApellido(rs.getString("apellido"));
        c.setNombre(rs.getString("nombre"));
        c.setTipoDocumento(TipoDocumento.valueOf(rs.getString("tipo_documento")));
        c.setNroDocumento(rs.getString("nro_documento"));
        Date fechaNac = rs.getDate("fecha_nacimiento");
        c.setFechaNacimiento(fechaNac != null ? fechaNac.toLocalDate() : null);
        c.setGenero(rs.getString("genero"));
        c.setNacionalidad(rs.getString("nacionalidad"));
        c.setEmail(rs.getString("email"));
        c.setEscolaridad(rs.getString("escolaridad"));
        c.setEliminado(rs.getBoolean("eliminado"));
        return c;
    };

    public CandidatoDAORelacional(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean insertar(Candidato c) {
        String sql = """
                INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento,
                                       fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        return jdbcTemplate.update(sql,
                c.getNroCandidato(),
                c.getApellido(),
                c.getNombre(),
                c.getTipoDocumento().name(),
                c.getNroDocumento(),
                Date.valueOf(c.getFechaNacimiento()),
                c.getGenero(),
                c.getNacionalidad(),
                c.getEmail(),
                c.getEscolaridad(),
                Boolean.TRUE.equals(c.getEliminado())) > 0;
    }

    @Override
    public boolean actualizar(Candidato c) {
        String sql = """
                UPDATE candidato
                SET apellido = ?, nombre = ?, tipo_documento = ?, nro_documento = ?,
                    fecha_nacimiento = ?, genero = ?, nacionalidad = ?, email = ?, escolaridad = ?, eliminado = ?
                WHERE nro_candidato = ?
                """;
        return jdbcTemplate.update(sql,
                c.getApellido(),
                c.getNombre(),
                c.getTipoDocumento().name(),
                c.getNroDocumento(),
                Date.valueOf(c.getFechaNacimiento()),
                c.getGenero(),
                c.getNacionalidad(),
                c.getEmail(),
                c.getEscolaridad(),
                Boolean.TRUE.equals(c.getEliminado()),
                c.getNroCandidato()) > 0;
    }

    @Override
    public Optional<Candidato> buscarPorId(Long id) {
        String sql = """
                SELECT id_candidato, nro_candidato, apellido, nombre, tipo_documento, nro_documento,
                       fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado
                FROM candidato
                WHERE id_candidato = ?
                """;
        List<Candidato> resultados = jdbcTemplate.query(sql, CANDIDATO_ROW_MAPPER, id);
        return resultados.stream().findFirst();
    }

    @Override
    public Optional<Candidato> buscarPorDocumento(TipoDocumento tipoDocumento, String nroDocumento) {
        String sql = """
                SELECT id_candidato, nro_candidato, apellido, nombre, tipo_documento, nro_documento,
                       fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado
                FROM candidato
                WHERE tipo_documento = ? AND nro_documento = ? AND eliminado = FALSE
                """;
        List<Candidato> resultados = jdbcTemplate.query(sql, CANDIDATO_ROW_MAPPER, tipoDocumento.name(), nroDocumento);
        return resultados.stream().findFirst();
    }

    @Override
    public Optional<Candidato> buscarPorNroCandidato(String nroCandidato) {
        String sql = """
                SELECT id_candidato, nro_candidato, apellido, nombre, tipo_documento, nro_documento,
                       fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado
                FROM candidato
                WHERE nro_candidato = ?
                """;
        List<Candidato> resultados = jdbcTemplate.query(sql, CANDIDATO_ROW_MAPPER, nroCandidato);
        return resultados.stream().findFirst();
    }

    @Override
    public List<Candidato> buscarPorCriterios(String apellido, String nombre, String nroCandidato) {
        String apFiltro = (apellido == null || apellido.isBlank()) ? null : apellido.trim();
        String nomFiltro = (nombre == null || nombre.isBlank()) ? null : nombre.trim();
        String nroFiltro = (nroCandidato == null || nroCandidato.isBlank()) ? null : nroCandidato.trim();
        StringBuilder sql = new StringBuilder("""
                SELECT id_candidato, nro_candidato, apellido, nombre, tipo_documento, nro_documento,
                       fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado
                FROM candidato
                WHERE eliminado = FALSE
                """);
        java.util.List<Object> params = new java.util.ArrayList<>();
        if (apFiltro != null) {
            sql.append(" AND UPPER(apellido) LIKE UPPER(CONCAT('%', ?, '%'))");
            params.add(apFiltro);
        }
        if (nomFiltro != null) {
            sql.append(" AND UPPER(nombre) LIKE UPPER(CONCAT('%', ?, '%'))");
            params.add(nomFiltro);
        }
        if (nroFiltro != null) {
            sql.append(" AND nro_candidato LIKE CONCAT('%', ?, '%')");
            params.add(nroFiltro);
        }
        sql.append(" ORDER BY apellido, nombre");
        return jdbcTemplate.query(sql.toString(), CANDIDATO_ROW_MAPPER, params.toArray());
    }

    @Override
    public List<Candidato> listarTodos() {
        String sql = """
                SELECT id_candidato, nro_candidato, apellido, nombre, tipo_documento, nro_documento,
                       fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado
                FROM candidato
                WHERE eliminado = FALSE
                ORDER BY apellido, nombre
                """;
        return jdbcTemplate.query(sql, CANDIDATO_ROW_MAPPER);
    }
}
