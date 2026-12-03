package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IPerfilDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.Competencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.CompetenciaRequerida;
import ar.edu.utn.frsf.deso.evaluaciones.model.Empresa;
import ar.edu.utn.frsf.deso.evaluaciones.model.Perfil;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoCompetencia;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementación relacional con PostgreSQL/JdbcTemplate para {@link IPerfilDAO}.
 */
@Repository
public class PerfilDAORelacional implements IPerfilDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Perfil> PERFIL_ROW_MAPPER = (rs, rowNum) -> {
        Perfil p = new Perfil();
        p.setId(rs.getLong("id_perfil"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setActivo(rs.getBoolean("activo"));
        p.setEmpresa(new Empresa(rs.getLong("id_empresa"), rs.getString("empresa_nombre")));
        return p;
    };

    private static final RowMapper<CompetenciaRequerida> COMP_REQUERIDA_ROW_MAPPER = (rs, rowNum) -> {
        Competencia comp = new Competencia();
        comp.setId(rs.getLong("id_competencia"));
        comp.setCodigo(rs.getString("codigo"));
        comp.setNombre(rs.getString("nombre"));
        comp.setDescripcion(rs.getString("descripcion"));
        comp.setTipo(TipoCompetencia.valueOf(rs.getString("tipo")));
        comp.setActivo(rs.getBoolean("activo"));

        CompetenciaRequerida req = new CompetenciaRequerida();
        req.setId(rs.getLong("id_comp_requerida"));
        req.setPuntajeMinimo(rs.getDouble("puntaje_minimo"));
        req.setCompetencia(comp);
        return req;
    };

    public PerfilDAORelacional(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean insertar(Perfil perfil) {
        String sqlPerfil = """
                INSERT INTO perfil (id_empresa, codigo, nombre, descripcion, activo)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id_perfil
                """;
        Long idPerfil = jdbcTemplate.queryForObject(
                sqlPerfil,
                Long.class,
                perfil.getEmpresa().getId(),
                perfil.getCodigo(),
                perfil.getNombre(),
                perfil.getDescripcion(),
                Boolean.TRUE.equals(perfil.getActivo())
        );
        if (idPerfil == null) {
            return false;
        }
        perfil.setId(idPerfil);

        String sqlCompReq = """
                INSERT INTO competencia_requerida (id_perfil, id_competencia, puntaje_minimo)
                VALUES (?, ?, ?)
                RETURNING id_comp_requerida
                """;
        for (CompetenciaRequerida req : perfil.getCompetenciasRequeridas()) {
            Long idReq = jdbcTemplate.queryForObject(
                    sqlCompReq,
                    Long.class,
                    idPerfil,
                    req.getCompetencia().getId(),
                    req.getPuntajeMinimo()
            );
            req.setId(idReq);
        }
        return true;
    }

    @Override
    public List<Perfil> buscarActivos() {
        String sql = """
                SELECT p.id_perfil, p.codigo, p.nombre, p.descripcion, p.activo,
                       e.id_empresa, e.nombre AS empresa_nombre
                FROM perfil p
                INNER JOIN empresa e ON e.id_empresa = p.id_empresa
                WHERE p.activo = TRUE
                ORDER BY p.nombre
                """;
        List<Perfil> perfiles = jdbcTemplate.query(sql, PERFIL_ROW_MAPPER);
        perfiles.forEach(p -> p.setCompetenciasRequeridas(cargarCompetenciasRequeridas(p.getId())));
        return perfiles;
    }

    @Override
    public Optional<Perfil> buscarPorId(Long id) {
        String sql = """
                SELECT p.id_perfil, p.codigo, p.nombre, p.descripcion, p.activo,
                       e.id_empresa, e.nombre AS empresa_nombre
                FROM perfil p
                INNER JOIN empresa e ON e.id_empresa = p.id_empresa
                WHERE p.id_perfil = ?
                """;
        Optional<Perfil> perfilOpt = jdbcTemplate.query(sql, PERFIL_ROW_MAPPER, id).stream().findFirst();
        perfilOpt.ifPresent(p -> p.setCompetenciasRequeridas(cargarCompetenciasRequeridas(p.getId())));
        return perfilOpt;
    }

    @Override
    public boolean existePorCodigo(String codigo) {
        String sql = "SELECT COUNT(*) FROM perfil WHERE UPPER(codigo) = UPPER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, codigo);
        return count != null && count > 0;
    }

    @Override
    public boolean existePorNombre(String nombre) {
        String sql = "SELECT COUNT(*) FROM perfil WHERE UPPER(nombre) = UPPER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, nombre);
        return count != null && count > 0;
    }

    private List<CompetenciaRequerida> cargarCompetenciasRequeridas(Long idPerfil) {
        String sql = """
                SELECT cr.id_comp_requerida, cr.puntaje_minimo,
                       c.id_competencia, c.codigo, c.nombre, c.descripcion, c.tipo, c.activo
                FROM competencia_requerida cr
                INNER JOIN competencia c ON c.id_competencia = cr.id_competencia
                WHERE cr.id_perfil = ?
                ORDER BY c.nombre
                """;
        return jdbcTemplate.query(sql, COMP_REQUERIDA_ROW_MAPPER, idPerfil);
    }
}
