package ar.edu.utn.frsf.deso.evaluaciones.model;

/**
 * Asociación entre un Perfil y una Competencia indicando el puntaje mínimo requerido.
 */
public class CompetenciaRequerida {
    private Long id;
    private Competencia competencia;
    private Double puntajeMinimo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Competencia getCompetencia() { return competencia; }
    public void setCompetencia(Competencia competencia) { this.competencia = competencia; }

    public Double getPuntajeMinimo() { return puntajeMinimo != null ? puntajeMinimo : 0.0; }
    public void setPuntajeMinimo(Double puntajeMinimo) { this.puntajeMinimo = puntajeMinimo; }

    public boolean cumpleMinimo(Double puntajeObtenido) {
        return puntajeObtenido != null && puntajeObtenido >= getPuntajeMinimo();
    }
}
