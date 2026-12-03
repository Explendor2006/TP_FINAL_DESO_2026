package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.ICuestionarioDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.BloqueCuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.Cuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.EstadoCuestionario;
import ar.edu.utn.frsf.deso.evaluaciones.model.OpcionRespuesta;
import ar.edu.utn.frsf.deso.evaluaciones.model.Pregunta;
import ar.edu.utn.frsf.deso.evaluaciones.model.RespuestaCandidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoPregunta;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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

    private static final RowMapper<BloqueCuestionario> BLOQUE_ROW_MAPPER = (rs, rowNum) -> {
        BloqueCuestionario b = new BloqueCuestionario();
        b.setId(rs.getLong("id_bloque"));
        b.setIdCuestionario(rs.getLong("id_cuestionario"));
        b.setNumero(rs.getInt("numero"));
        b.setCompletado(rs.getBoolean("completado"));
        return b;
    };

    private static final RowMapper<RespuestaCandidato> RESPUESTA_ROW_MAPPER = (rs, rowNum) -> {
        RespuestaCandidato r = new RespuestaCandidato();
        r.setId(rs.getLong("id_respuesta"));
        r.setIdBloque(rs.getLong("id_bloque"));
        r.setIdPregunta(rs.getLong("id_pregunta"));
        long idOpcion = rs.getLong("id_opcion");
        r.setIdOpcionSeleccionada(rs.wasNull() ? null : idOpcion);
        r.setFechaRespuesta(toLocalDateTime(rs.getTimestamp("fecha_respuesta")));
        r.setOrden(rs.getInt("orden"));
        return r;
    };

    private static final RowMapper<Pregunta> PREGUNTA_ROW_MAPPER = (rs, rowNum) -> {
        Pregunta p = new Pregunta();
        p.setId(rs.getLong("id_pregunta"));
        p.setIdFactor(rs.getLong("id_factor"));
        long idGrupo = rs.getLong("id_grupo_opcion");
        p.setIdGrupoOpcion(rs.wasNull() ? null : idGrupo);
        p.setNombre(rs.getString("nombre"));
        p.setEnunciado(rs.getString("enunciado"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setTipo(TipoPregunta.valueOf(rs.getString("tipo")));
        p.setActiva(rs.getBoolean("activa"));
        return p;
    };

    private static final RowMapper<OpcionRespuesta> OPCION_ROW_MAPPER = (rs, rowNum) -> {
        OpcionRespuesta o = new OpcionRespuesta();
        o.setId(rs.getLong("id_opcion"));
        o.setIdPregunta(rs.getLong("id_pregunta"));
        o.setTexto(rs.getString("texto"));
        o.setPuntaje(rs.getDouble("puntaje"));
        o.setOrden(rs.getInt("orden"));
        return o;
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
                RETURNING id_cuestionario
                """;
        LocalDateTime fechaCreacion = c.getFechaCreacion() != null ? c.getFechaCreacion() : LocalDateTime.now();
        Long id = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                c.getIdEvaluacion(),
                c.getIdCandidato(),
                c.getIdConsultor(),
                Timestamp.valueOf(fechaCreacion),
                c.getEstado().name(),
                c.getClaveIngreso(),
                c.getCantidadPreguntasPorFactor(),
                c.getCantidadPreguntasPorBloque(),
                c.getTiempoMaximo(),
                c.getCantidadAccesos() != null ? c.getCantidadAccesos() : 0
        );
        if (id == null) {
            return false;
        }
        c.setId(id);
        c.setFechaCreacion(fechaCreacion);
        return true;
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
    public Optional<Cuestionario> buscarPorId(Long idCuestionario) {
        String sql = """
                SELECT id_cuestionario, id_evaluacion, id_candidato, id_consultor, fecha_creacion,
                       fecha_inicio, fecha_fin, estado, clave_ingreso, cant_preguntas_por_factor,
                       cant_preguntas_por_bloque, tiempo_maximo, cantidad_accesos, fecha_ultimo_acceso
                FROM cuestionario
                WHERE id_cuestionario = ?
                """;
        return jdbcTemplate.query(sql, CUESTIONARIO_ROW_MAPPER, idCuestionario).stream().findFirst();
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

    @Override
    public boolean guardarBloques(Long idCuestionario, List<BloqueCuestionario> bloques) {
        String sqlBloque = """
                INSERT INTO bloque_cuestionario (id_cuestionario, numero, completado)
                VALUES (?, ?, ?)
                RETURNING id_bloque
                """;
        String sqlRespuesta = """
                INSERT INTO respuesta_candidato (id_bloque, id_pregunta, id_opcion, fecha_respuesta, orden)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id_respuesta
                """;
        for (BloqueCuestionario bloque : bloques) {
            bloque.setIdCuestionario(idCuestionario);
            Long idBloque = jdbcTemplate.queryForObject(
                    sqlBloque,
                    Long.class,
                    idCuestionario,
                    bloque.getNumero(),
                    Boolean.TRUE.equals(bloque.getCompletado())
            );
            if (idBloque == null) {
                return false;
            }
            bloque.setId(idBloque);

            for (RespuestaCandidato r : bloque.getRespuestas()) {
                r.setIdBloque(idBloque);
                Long idRespuesta = jdbcTemplate.queryForObject(
                        sqlRespuesta,
                        Long.class,
                        idBloque,
                        r.getIdPregunta(),
                        r.getIdOpcionSeleccionada(),
                        toTimestamp(r.getFechaRespuesta()),
                        r.getOrden()
                );
                r.setId(idRespuesta);
            }
        }
        return true;
    }

    @Override
    public List<BloqueCuestionario> buscarBloquesPorCuestionario(Long idCuestionario) {
        String sqlBloques = """
                SELECT id_bloque, id_cuestionario, numero, completado
                FROM bloque_cuestionario
                WHERE id_cuestionario = ?
                ORDER BY numero ASC
                """;
        List<BloqueCuestionario> bloques = jdbcTemplate.query(sqlBloques, BLOQUE_ROW_MAPPER, idCuestionario);
        String sqlRespuestas = """
                SELECT id_respuesta, id_bloque, id_pregunta, id_opcion, fecha_respuesta, orden
                FROM respuesta_candidato
                WHERE id_bloque = ?
                ORDER BY orden ASC
                """;
        for (BloqueCuestionario bloque : bloques) {
            bloque.setRespuestas(jdbcTemplate.query(sqlRespuestas, RESPUESTA_ROW_MAPPER, bloque.getId()));
        }
        return bloques;
    }

    @Override
    public boolean actualizarBloqueYRespuestas(BloqueCuestionario bloque) {
        String sqlResp = """
                UPDATE respuesta_candidato
                SET id_opcion = ?, fecha_respuesta = ?
                WHERE id_respuesta = ?
                """;
        for (RespuestaCandidato r : bloque.getRespuestas()) {
            jdbcTemplate.update(sqlResp,
                    r.getIdOpcionSeleccionada(),
                    toTimestamp(r.getFechaRespuesta()),
                    r.getId());
        }
        String sqlBloque = """
                UPDATE bloque_cuestionario
                SET completado = ?
                WHERE id_bloque = ?
                """;
        return jdbcTemplate.update(sqlBloque, Boolean.TRUE.equals(bloque.getCompletado()), bloque.getId()) > 0;
    }

    @Override
    public List<Pregunta> buscarPreguntasActivasPorFactor(Long idFactor) {
        String sql = """
                SELECT id_pregunta, id_factor, id_grupo_opcion, nombre, enunciado, descripcion, tipo, activa
                FROM pregunta
                WHERE id_factor = ? AND activa = TRUE
                ORDER BY id_pregunta ASC
                """;
        List<Pregunta> preguntas = jdbcTemplate.query(sql, PREGUNTA_ROW_MAPPER, idFactor);
        preguntas.forEach(this::cargarOpciones);
        return preguntas;
    }

    @Override
    public List<Pregunta> buscarPreguntasPorIds(Collection<Long> idsPreguntas) {
        if (idsPreguntas == null || idsPreguntas.isEmpty()) {
            return Collections.emptyList();
        }
        String placeholders = idsPreguntas.stream().map(id -> "?").collect(Collectors.joining(","));
        String sql = """
                SELECT id_pregunta, id_factor, id_grupo_opcion, nombre, enunciado, descripcion, tipo, activa
                FROM pregunta
                WHERE id_pregunta IN (%s)
                ORDER BY id_pregunta ASC
                """.formatted(placeholders);
        List<Pregunta> preguntas = jdbcTemplate.query(sql, PREGUNTA_ROW_MAPPER, idsPreguntas.toArray());
        preguntas.forEach(this::cargarOpciones);
        return preguntas;
    }

    private void cargarOpciones(Pregunta pregunta) {
        String sql = """
                SELECT id_opcion, id_pregunta, texto, puntaje, orden
                FROM opcion_respuesta
                WHERE id_pregunta = ?
                ORDER BY orden ASC
                """;
        pregunta.setOpciones(jdbcTemplate.query(sql, OPCION_ROW_MAPPER, pregunta.getId()));
    }

    private static LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts != null ? ts.toLocalDateTime() : null;
    }

    private static Timestamp toTimestamp(LocalDateTime dt) {
        return dt != null ? Timestamp.valueOf(dt) : null;
    }
}
