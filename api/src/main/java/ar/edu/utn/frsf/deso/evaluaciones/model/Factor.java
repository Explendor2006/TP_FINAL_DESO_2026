package ar.edu.utn.frsf.deso.evaluaciones.model;

/**
 * Factor perteneciente a una competencia que agrupa preguntas de evaluación.
 */
public class Factor {
    private Long id;
    private Long idCompetencia;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer orden;
    private Boolean activo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdCompetencia() { return idCompetencia; }
    public void setIdCompetencia(Long idCompetencia) { this.idCompetencia = idCompetencia; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Integer getOrden() { return orden; }
    public void setOrden(Integer orden) { this.orden = orden; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public boolean estaActivo() {
        return Boolean.TRUE.equals(activo);
    }
}
