package ar.edu.utn.frsf.deso.evaluaciones.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Resultado consolidado de un cuestionario completado.
 */
public class Resultado {
    private Long id;
    private Long idCuestionario;
    private LocalDateTime fechaCalculo;
    private List<ResultadoCompetencia> competencias = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdCuestionario() { return idCuestionario; }
    public void setIdCuestionario(Long idCuestionario) { this.idCuestionario = idCuestionario; }

    public LocalDateTime getFechaCalculo() { return fechaCalculo; }
    public void setFechaCalculo(LocalDateTime fechaCalculo) { this.fechaCalculo = fechaCalculo; }

    public List<ResultadoCompetencia> getCompetencias() { return competencias; }
    public void setCompetencias(List<ResultadoCompetencia> competencias) {
        this.competencias = competencias != null ? competencias : new ArrayList<>();
    }
}
