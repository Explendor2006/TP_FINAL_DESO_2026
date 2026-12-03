package ar.edu.utn.frsf.deso.evaluaciones.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Competencia técnica o actitudinal compuesta por factores evaluables.
 */
public class Competencia {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private TipoCompetencia tipo;
    private Boolean activo;
    private List<Factor> factores = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public TipoCompetencia getTipo() { return tipo; }
    public void setTipo(TipoCompetencia tipo) { this.tipo = tipo; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public List<Factor> getFactores() { return factores; }
    public void setFactores(List<Factor> factores) {
        this.factores = factores != null ? factores : new ArrayList<>();
    }

    public boolean estaActivo() {
        return Boolean.TRUE.equals(activo);
    }

    public int cantidadFactores() {
        return factores.size();
    }
}
