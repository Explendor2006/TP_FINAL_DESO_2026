package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IGrupoOpcionRespuestaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.GrupoOpcionRespuesta;
import ar.edu.utn.frsf.deso.evaluaciones.model.ItemOpcionRespuesta;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementación relacional con PostgreSQL/JdbcTemplate para {@link IGrupoOpcionRespuestaDAO}.
 */
@Repository
public class GrupoOpcionRespuestaDAORelacional implements IGrupoOpcionRespuestaDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<GrupoOpcionRespuesta> GRUPO_ROW_MAPPER = (rs, rowNum) -> {
        GrupoOpcionRespuesta grupo = new GrupoOpcionRespuesta();
        grupo.setId(rs.getLong("id_grupo_opcion"));
        grupo.setNombre(rs.getString("nombre"));
        grupo.setDescripcion(rs.getString("descripcion"));
        grupo.setActivo(rs.getBoolean("activo"));
        return grupo;
    };

    private static final RowMapper<ItemOpcionRespuesta> ITEM_ROW_MAPPER = (rs, rowNum) -> {
        ItemOpcionRespuesta item = new ItemOpcionRespuesta();
        item.setId(rs.getLong("id_item"));
        item.setIdGrupoOpcion(rs.getLong("id_grupo_opcion"));
        item.setOrden(rs.getInt("orden"));
        item.setDescripcion(rs.getString("descripcion"));
        return item;
    };

    public GrupoOpcionRespuestaDAORelacional(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public boolean insertar(GrupoOpcionRespuesta grupo) {
        String sql = """
                INSERT INTO grupo_opcion_respuesta (nombre, descripcion, activo)
                VALUES (?, ?, ?)
                RETURNING id_grupo_opcion
                """;
        Long idGenerado = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                grupo.getNombre(),
                grupo.getDescripcion(),
                grupo.getActivo() == null || Boolean.TRUE.equals(grupo.getActivo())
        );
        if (idGenerado == null) {
            return false;
        }
        grupo.setId(idGenerado);
        insertarItems(idGenerado, grupo.getItems());
        return true;
    }

    @Override
    @Transactional
    public boolean actualizar(GrupoOpcionRespuesta grupo) {
        String sql = """
                UPDATE grupo_opcion_respuesta
                SET nombre = ?, descripcion = ?, activo = ?
                WHERE id_grupo_opcion = ?
                """;
        int actualizados = jdbcTemplate.update(
                sql,
                grupo.getNombre(),
                grupo.getDescripcion(),
                Boolean.TRUE.equals(grupo.getActivo()),
                grupo.getId()
        );
        if (actualizados == 0) {
            return false;
        }
        if (grupo.getItems() != null && !grupo.getItems().isEmpty()) {
            jdbcTemplate.update("DELETE FROM item_opcion_respuesta WHERE id_grupo_opcion = ?", grupo.getId());
            insertarItems(grupo.getId(), grupo.getItems());
        }
        return true;
    }

    @Override
    public List<GrupoOpcionRespuesta> buscarPorNombre(String nombre) {
        String filtro = (nombre == null || nombre.isBlank()) ? null : nombre.trim();
        StringBuilder sql = new StringBuilder("""
                SELECT id_grupo_opcion, nombre, descripcion, activo
                FROM grupo_opcion_respuesta
                WHERE activo = TRUE
                """);
        List<GrupoOpcionRespuesta> grupos;
        if (filtro != null) {
            sql.append(" AND UPPER(nombre) LIKE UPPER(CONCAT('%', ?, '%'))");
            sql.append(" ORDER BY nombre");
            grupos = jdbcTemplate.query(sql.toString(), GRUPO_ROW_MAPPER, filtro);
        } else {
            sql.append(" ORDER BY nombre");
            grupos = jdbcTemplate.query(sql.toString(), GRUPO_ROW_MAPPER);
        }
        grupos.forEach(g -> g.setItems(cargarItems(g.getId())));
        return grupos;
    }

    @Override
    public Optional<GrupoOpcionRespuesta> buscarPorId(Long id) {
        String sql = """
                SELECT id_grupo_opcion, nombre, descripcion, activo
                FROM grupo_opcion_respuesta
                WHERE id_grupo_opcion = ?
                """;
        List<GrupoOpcionRespuesta> resultados = jdbcTemplate.query(sql, GRUPO_ROW_MAPPER, id);
        if (resultados.isEmpty()) {
            return Optional.empty();
        }
        GrupoOpcionRespuesta grupo = resultados.get(0);
        grupo.setItems(cargarItems(grupo.getId()));
        return Optional.of(grupo);
    }

    @Override
    public boolean existePorNombre(String nombre) {
        String sql = "SELECT COUNT(*) FROM grupo_opcion_respuesta WHERE UPPER(nombre) = UPPER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, nombre);
        return count != null && count > 0;
    }

    private void insertarItems(Long idGrupo, List<ItemOpcionRespuesta> items) {
        String sqlItem = """
                INSERT INTO item_opcion_respuesta (id_grupo_opcion, orden, descripcion)
                VALUES (?, ?, ?)
                RETURNING id_item
                """;
        for (ItemOpcionRespuesta item : items) {
            item.setIdGrupoOpcion(idGrupo);
            Long idItem = jdbcTemplate.queryForObject(
                    sqlItem,
                    Long.class,
                    idGrupo,
                    item.getOrden(),
                    item.getDescripcion()
            );
            item.setId(idItem);
        }
    }

    private List<ItemOpcionRespuesta> cargarItems(Long idGrupo) {
        String sql = """
                SELECT id_item, id_grupo_opcion, orden, descripcion
                FROM item_opcion_respuesta
                WHERE id_grupo_opcion = ?
                ORDER BY orden
                """;
        return jdbcTemplate.query(sql, ITEM_ROW_MAPPER, idGrupo);
    }
}
