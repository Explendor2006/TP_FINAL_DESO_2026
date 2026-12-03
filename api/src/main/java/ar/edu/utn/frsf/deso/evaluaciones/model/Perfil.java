package ar.edu.utn.frsf.deso.evaluaciones.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Puesto o función requerida por una empresa con sus competencias y ponderaciones mínimas.
 */
public class Perfil {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Boolean activo;
    private Empresa empresa;
    private List<CompetenciaRequerida> competenciasRequeridas = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public Empresa getEmpresa() { return empresa; }
    public void setEmpresa(Empresa empresa) { this.empresa = empresa; }

    public List<CompetenciaRequerida> getCompetenciasRequeridas() { return competenciasRequeridas; }
    public void setCompetenciasRequeridas(List<CompetenciaRequerida> competenciasRequeridas) {
        this.competenciasRequeridas = competenciasRequeridas != null ? competenciasRequeridas : new ArrayList<>();
    }

    public boolean estaActivo() {
        return Boolean.TRUE.equals(activo);
    }

    public double calcularPuntajeRequeridoTotal() {
        return competenciasRequeridas.stream()
                .mapToDouble(CompetenciaRequerida::getPuntajeMinimo)
                .sum();
    }

    public int cantidadCompetencias() {
        return competenciasRequeridas.size();
    }
}
