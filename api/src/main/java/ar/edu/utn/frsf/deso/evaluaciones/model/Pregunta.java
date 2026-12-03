package ar.edu.utn.frsf.deso.evaluaciones.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Pregunta asociada a un factor con sus opciones de respuesta ponderadas.
 */
public class Pregunta {
    private Long id;
    private Long idFactor;
    private Long idGrupoOpcion;
    private String nombre;
    private String enunciado;
    private String descripcion;
    private TipoPregunta tipo;
    private Boolean activa;
    private List<OpcionRespuesta> opciones = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdFactor() { return idFactor; }
    public void setIdFactor(Long idFactor) { this.idFactor = idFactor; }

    public Long getIdGrupoOpcion() { return idGrupoOpcion; }
    public void setIdGrupoOpcion(Long idGrupoOpcion) { this.idGrupoOpcion = idGrupoOpcion; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) { this.enunciado = enunciado; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public TipoPregunta getTipo() { return tipo; }
    public void setTipo(TipoPregunta tipo) { this.tipo = tipo; }

    public Boolean getActiva() { return activa; }
    public void setActiva(Boolean activa) { this.activa = activa; }

    public List<OpcionRespuesta> getOpciones() { return opciones; }
    public void setOpciones(List<OpcionRespuesta> opciones) {
        this.opciones = opciones != null ? opciones : new ArrayList<>();
    }

    public boolean esActiva() {
        return Boolean.TRUE.equals(activa);
    }

    public int cantidadOpciones() {
        return opciones.size();
    }
}
