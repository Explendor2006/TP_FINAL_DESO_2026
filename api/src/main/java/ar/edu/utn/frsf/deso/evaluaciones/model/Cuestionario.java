package ar.edu.utn.frsf.deso.evaluaciones.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Cuestionario asignado a un candidato dentro de una evaluación.
 */
public class Cuestionario {
    private Long id;
    private Long idEvaluacion;
    private Long idCandidato;
    private Long idConsultor;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private EstadoCuestionario estado;
    private String claveIngreso;
    private Integer cantidadPreguntasPorFactor;
    private Integer cantidadPreguntasPorBloque;
    private Integer tiempoMaximo;
    private Integer cantidadAccesos;
    private LocalDateTime fechaUltimoAcceso;
    private List<BloqueCuestionario> bloques = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdEvaluacion() { return idEvaluacion; }
    public void setIdEvaluacion(Long idEvaluacion) { this.idEvaluacion = idEvaluacion; }

    public Long getIdCandidato() { return idCandidato; }
    public void setIdCandidato(Long idCandidato) { this.idCandidato = idCandidato; }

    public Long getIdConsultor() { return idConsultor; }
    public void setIdConsultor(Long idConsultor) { this.idConsultor = idConsultor; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDateTime fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDateTime getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDateTime fechaFin) { this.fechaFin = fechaFin; }

    public EstadoCuestionario getEstado() { return estado; }
    public void setEstado(EstadoCuestionario estado) { this.estado = estado; }

    public String getClaveIngreso() { return claveIngreso; }
    public void setClaveIngreso(String claveIngreso) { this.claveIngreso = claveIngreso; }

    public Integer getCantidadPreguntasPorFactor() { return cantidadPreguntasPorFactor; }
    public void setCantidadPreguntasPorFactor(Integer cantidadPreguntasPorFactor) {
        this.cantidadPreguntasPorFactor = cantidadPreguntasPorFactor;
    }

    public Integer getCantidadPreguntasPorBloque() { return cantidadPreguntasPorBloque; }
    public void setCantidadPreguntasPorBloque(Integer cantidadPreguntasPorBloque) {
        this.cantidadPreguntasPorBloque = cantidadPreguntasPorBloque;
    }

    public Integer getTiempoMaximo() { return tiempoMaximo; }
    public void setTiempoMaximo(Integer tiempoMaximo) { this.tiempoMaximo = tiempoMaximo; }

    public Integer getCantidadAccesos() { return cantidadAccesos; }
    public void setCantidadAccesos(Integer cantidadAccesos) { this.cantidadAccesos = cantidadAccesos; }

    public LocalDateTime getFechaUltimoAcceso() { return fechaUltimoAcceso; }
    public void setFechaUltimoAcceso(LocalDateTime fechaUltimoAcceso) { this.fechaUltimoAcceso = fechaUltimoAcceso; }

    public List<BloqueCuestionario> getBloques() { return bloques; }
    public void setBloques(List<BloqueCuestionario> bloques) {
        this.bloques = bloques != null ? bloques : new ArrayList<>();
    }

    public boolean estaCompleto() {
        return estado == EstadoCuestionario.COMPLETO;
    }

    public boolean estaVigenteParaIngreso() {
        return estado == EstadoCuestionario.ACTIVO || estado == EstadoCuestionario.EN_PROCESO;
    }

    public long tiempoRestante() {
        if (fechaInicio == null || tiempoMaximo == null) {
            return tiempoMaximo != null ? tiempoMaximo : 0L;
        }
        long transcurrido = Duration.between(fechaInicio, LocalDateTime.now()).toMinutes();
        return Math.max(0L, tiempoMaximo - transcurrido);
    }

    public double porcentajeAvance() {
        if (bloques.isEmpty()) {
            return 0.0;
        }
        long completados = bloques.stream().filter(BloqueCuestionario::estaCompletado).count();
        return (completados * 100.0) / bloques.size();
    }
}
