package ar.edu.utn.frsf.deso.evaluaciones.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Evaluación creada por un consultor para un perfil con un grupo de cuestionarios.
 */
public class Evaluacion {
    private Long id;
    private Long idPerfil;
    private Long idConsultor;
    private String nroEvaluacion;
    private LocalDateTime fechaCreacion;
    private List<Cuestionario> cuestionarios = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdPerfil() { return idPerfil; }
    public void setIdPerfil(Long idPerfil) { this.idPerfil = idPerfil; }

    public Long getIdConsultor() { return idConsultor; }
    public void setIdConsultor(Long idConsultor) { this.idConsultor = idConsultor; }

    public String getNroEvaluacion() { return nroEvaluacion; }
    public void setNroEvaluacion(String nroEvaluacion) { this.nroEvaluacion = nroEvaluacion; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public List<Cuestionario> getCuestionarios() { return cuestionarios; }
    public void setCuestionarios(List<Cuestionario> cuestionarios) {
        this.cuestionarios = cuestionarios != null ? cuestionarios : new ArrayList<>();
    }

    public int cantidadCandidatos() {
        return cuestionarios.size();
    }
}
