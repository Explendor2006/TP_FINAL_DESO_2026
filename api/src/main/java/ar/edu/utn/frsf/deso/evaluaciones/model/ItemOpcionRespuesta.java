package ar.edu.utn.frsf.deso.evaluaciones.model;

/**
 * Ítem perteneciente a un GrupoOpcionRespuesta con su orden de visualización.
 */
public class ItemOpcionRespuesta {
    private Long id;
    private Long idGrupoOpcion;
    private Integer orden;
    private String descripcion;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdGrupoOpcion() { return idGrupoOpcion; }
    public void setIdGrupoOpcion(Long idGrupoOpcion) { this.idGrupoOpcion = idGrupoOpcion; }

    public Integer getOrden() { return orden; }
    public void setOrden(Integer orden) { this.orden = orden; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
