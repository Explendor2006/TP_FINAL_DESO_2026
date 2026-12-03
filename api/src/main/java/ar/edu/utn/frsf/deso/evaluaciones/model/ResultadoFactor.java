package ar.edu.utn.frsf.deso.evaluaciones.model;

/**
 * Puntaje parcial obtenido en un factor dentro de una competencia evaluada.
 */
public class ResultadoFactor {
    private Long id;
    private Long idResultadoCompetencia;
    private Long idFactor;
    private Double puntajeObtenido;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdResultadoCompetencia() { return idResultadoCompetencia; }
    public void setIdResultadoCompetencia(Long idResultadoCompetencia) { this.idResultadoCompetencia = idResultadoCompetencia; }

    public Long getIdFactor() { return idFactor; }
    public void setIdFactor(Long idFactor) { this.idFactor = idFactor; }

    public Double getPuntajeObtenido() { return puntajeObtenido; }
    public void setPuntajeObtenido(Double puntajeObtenido) { this.puntajeObtenido = puntajeObtenido; }
}
