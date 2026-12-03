package ar.edu.utn.frsf.deso.evaluaciones.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Bloque (paso del wizard) en el que se agrupan las preguntas de un cuestionario.
 */
public class BloqueCuestionario {
    private Long id;
    private Long idCuestionario;
    private Integer numero;
    private Boolean completado;
    private List<RespuestaCandidato> respuestas = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdCuestionario() { return idCuestionario; }
    public void setIdCuestionario(Long idCuestionario) { this.idCuestionario = idCuestionario; }

    public Integer getNumero() { return numero; }
    public void setNumero(Integer numero) { this.numero = numero; }

    public Boolean getCompletado() { return completado; }
    public void setCompletado(Boolean completado) { this.completado = completado; }

    public List<RespuestaCandidato> getRespuestas() { return respuestas; }
    public void setRespuestas(List<RespuestaCandidato> respuestas) {
        this.respuestas = respuestas != null ? respuestas : new ArrayList<>();
    }

    public boolean estaCompletado() {
        return Boolean.TRUE.equals(completado);
    }

    public int cantidadRespuestas() {
        return respuestas.size();
    }
}
