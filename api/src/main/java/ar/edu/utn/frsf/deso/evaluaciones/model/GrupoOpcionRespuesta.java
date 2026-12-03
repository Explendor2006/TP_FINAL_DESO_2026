package ar.edu.utn.frsf.deso.evaluaciones.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Plantilla reutilizable de opciones de respuesta (CU 24 / CU 29).
 */
public class GrupoOpcionRespuesta {
    private Long id;
    private String nombre;
    private String descripcion;
    private Boolean activo;
    private List<ItemOpcionRespuesta> items = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public List<ItemOpcionRespuesta> getItems() { return items; }
    public void setItems(List<ItemOpcionRespuesta> items) {
        this.items = items != null ? items : new ArrayList<>();
    }
}
