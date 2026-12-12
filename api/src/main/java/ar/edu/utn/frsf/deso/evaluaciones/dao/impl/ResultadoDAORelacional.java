package ar.edu.utn.frsf.deso.evaluaciones.dao.impl;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IResultadoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.model.Resultado;
import ar.edu.utn.frsf.deso.evaluaciones.model.ResultadoCompetencia;
import ar.edu.utn.frsf.deso.evaluaciones.model.ResultadoFactor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementación relacional con PostgreSQL/JdbcTemplate para {@link IResultadoDAO}.
 */
@Repository
public class ResultadoDAORelacional implements IResultadoDAO {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Resultado> RESULTADO_ROW_MAPPER = (rs, rowNum) -> {
        Resultado r = new Resultado();
        r.setId(rs.getLong("id_resultado"));
        r.setIdCuestionario(rs.getLong("id_cuestionario"));
        Timestamp ts = rs.getTimestamp("fecha_calculo");
        r.setFechaCalculo(ts != null ? ts.toLocalDateTime() : null);
        return r;
    };

    private static final RowMapper<ResultadoCompetencia> RES_COMP_ROW_MAPPER = (rs, rowNum) -> {
        ResultadoCompetencia rc = new ResultadoCompetencia();
        rc.setId(rs.getLong("id_res_competencia"));
        rc.setIdResultado(rs.getLong("id_resultado"));
        rc.setIdCompetencia(rs.getLong("id_competencia"));
        rc.setPuntajeRequerido(rs.getDouble("puntaje_requerido"));
        rc.setPuntajeObtenido(rs.getDouble("puntaje_obtenido"));
        return rc;
    };

    private static final RowMapper<ResultadoFactor> RES_FACTOR_ROW_MAPPER = (rs, rowNum) -> {
        ResultadoFactor rf = new ResultadoFactor();
        rf.setId(rs.getLong("id_res_factor"));
        rf.setIdResultadoCompetencia(rs.getLong("id_res_competencia"));
        rf.setIdFactor(rs.getLong("id_factor"));
        rf.setPuntajeObtenido(rs.getDouble("puntaje_obtenido"));
        return rf;
    };

    public ResultadoDAORelacional(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean insertar(Resultado resultado) {
        String sqlResultado = """
                INSERT INTO resultado (id_cuestionario, fecha_calculo)
                VALUES (?, ?)
                RETURNING id_resultado
                """;
        LocalDateTime fechaCalculo = resultado.getFechaCalculo() != null
                ? resultado.getFechaCalculo()
                : LocalDateTime.now();
        Long idResultado = jdbcTemplate.queryForObject(
                sqlResultado,
                Long.class,
                resultado.getIdCuestionario(),
                Timestamp.valueOf(fechaCalculo)
        );
        if (idResultado == null) {
            return false;
        }
        resultado.setId(idResultado);
        resultado.setFechaCalculo(fechaCalculo);

        String sqlComp = """
                INSERT INTO resultado_competencia (id_resultado, id_competencia, puntaje_requerido, puntaje_obtenido)
                VALUES (?, ?, ?, ?)
                RETURNING id_res_competencia
                """;
        String sqlFactor = """
                INSERT INTO resultado_factor (id_res_competencia, id_factor, puntaje_obtenido)
                VALUES (?, ?, ?)
                RETURNING id_res_factor
                """;

        for (ResultadoCompetencia rc : resultado.getCompetencias()) {
            rc.setIdResultado(idResultado);
            Long idResComp = jdbcTemplate.queryForObject(
                    sqlComp,
                    Long.class,
                    idResultado,
                    rc.getIdCompetencia(),
                    rc.getPuntajeRequerido(),
                    rc.getPuntajeObtenido()
            );
            rc.setId(idResComp);

            for (ResultadoFactor rf : rc.getFactores()) {
                rf.setIdResultadoCompetencia(idResComp);
                Long idResFactor = jdbcTemplate.queryForObject(
                        sqlFactor,
                        Long.class,
                        idResComp,
                        rf.getIdFactor(),
                        rf.getPuntajeObtenido()
                );
                rf.setId(idResFactor);
            }
        }
        return true;
    }

    @Override
    public Optional<Resultado> buscarPorCuestionario(Long idCuestionario) {
        String sqlResultado = """
                SELECT id_resultado, id_cuestionario, fecha_calculo
                FROM resultado
                WHERE id_cuestionario = ?
                """;
        Optional<Resultado> resultadoOpt = jdbcTemplate.query(sqlResultado, RESULTADO_ROW_MAPPER, idCuestionario)
                .stream()
                .findFirst();

        resultadoOpt.ifPresent(resultado -> {
            String sqlComp = """
                    SELECT id_res_competencia, id_resultado, id_competencia, puntaje_requerido, puntaje_obtenido
                    FROM resultado_competencia
                    WHERE id_resultado = ?
                    ORDER BY id_res_competencia
                    """;
            List<ResultadoCompetencia> competencias = jdbcTemplate.query(sqlComp, RES_COMP_ROW_MAPPER, resultado.getId());
            String sqlFactor = """
                    SELECT id_res_factor, id_res_competencia, id_factor, puntaje_obtenido
                    FROM resultado_factor
                    WHERE id_res_competencia = ?
                    ORDER BY id_res_factor
                    """;
            for (ResultadoCompetencia rc : competencias) {
                rc.setFactores(jdbcTemplate.query(sqlFactor, RES_FACTOR_ROW_MAPPER, rc.getId()));
            }
            resultado.setCompetencias(competencias);
        });
        return resultadoOpt;
    }
}
