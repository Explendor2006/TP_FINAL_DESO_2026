package ar.edu.utn.frsf.deso.evaluaciones.model;

/**
 * Opción de respuesta concreta de una pregunta con su puntaje/ponderación.
 */
public class OpcionRespuesta {
    private Long id;
    private Long idPregunta;
    private String texto;
    private Double puntaje;
    private Integer orden;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdPregunta() { return idPregunta; }
    public void setIdPregunta(Long idPregunta) { this.idPregunta = idPregunta; }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }

    public Double getPuntaje() { return puntaje; }
    public void setPuntaje(Double puntaje) { this.puntaje = puntaje; }

    public Integer getOrden() { return orden; }
    public void setOrden(Integer orden) { this.orden = orden; }
}
