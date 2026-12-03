package ar.edu.utn.frsf.deso.evaluaciones.model;

import java.time.LocalDateTime;

/**
 * Respuesta registrada por un candidato para una pregunta dentro de un bloque.
 */
public class RespuestaCandidato {
    private Long id;
    private Long idBloque;
    private Long idPregunta;
    private Long idOpcionSeleccionada;
    private LocalDateTime fechaRespuesta;
    private Integer orden;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdBloque() { return idBloque; }
    public void setIdBloque(Long idBloque) { this.idBloque = idBloque; }

    public Long getIdPregunta() { return idPregunta; }
    public void setIdPregunta(Long idPregunta) { this.idPregunta = idPregunta; }

    public Long getIdOpcionSeleccionada() { return idOpcionSeleccionada; }
    public void setIdOpcionSeleccionada(Long idOpcionSeleccionada) { this.idOpcionSeleccionada = idOpcionSeleccionada; }

    public LocalDateTime getFechaRespuesta() { return fechaRespuesta; }
    public void setFechaRespuesta(LocalDateTime fechaRespuesta) { this.fechaRespuesta = fechaRespuesta; }

    public Integer getOrden() { return orden; }
    public void setOrden(Integer orden) { this.orden = orden; }
}
