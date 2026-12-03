package ar.edu.utn.frsf.deso.evaluaciones.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Puntaje obtenido en una competencia frente al mínimo requerido por el puesto.
 */
public class ResultadoCompetencia {
    private Long id;
    private Long idResultado;
    private Long idCompetencia;
    private Double puntajeObtenido;
    private Double puntajeRequerido;
    private List<ResultadoFactor> factores = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdResultado() { return idResultado; }
    public void setIdResultado(Long idResultado) { this.idResultado = idResultado; }

    public Long getIdCompetencia() { return idCompetencia; }
    public void setIdCompetencia(Long idCompetencia) { this.idCompetencia = idCompetencia; }

    public Double getPuntajeObtenido() { return puntajeObtenido != null ? puntajeObtenido : 0.0; }
    public void setPuntajeObtenido(Double puntajeObtenido) { this.puntajeObtenido = puntajeObtenido; }

    public Double getPuntajeRequerido() { return puntajeRequerido != null ? puntajeRequerido : 0.0; }
    public void setPuntajeRequerido(Double puntajeRequerido) { this.puntajeRequerido = puntajeRequerido; }

    public List<ResultadoFactor> getFactores() { return factores; }
    public void setFactores(List<ResultadoFactor> factores) {
        this.factores = factores != null ? factores : new ArrayList<>();
    }

    public boolean alcanzaMinimo() {
        return getPuntajeObtenido() >= getPuntajeRequerido();
    }

    public double diferenciaConRequerido() {
        return getPuntajeObtenido() - getPuntajeRequerido();
    }

    public double porcentajeLogro() {
        if (getPuntajeRequerido() == 0.0) {
            return 100.0;
        }
        return (getPuntajeObtenido() * 100.0) / getPuntajeRequerido();
    }
}
