package ar.edu.utn.frsf.deso.evaluaciones.model;

/**
 * Empresa cliente que solicita la cobertura de un puesto.
 */
public class Empresa {
    private Long id;
    private String nombre;

    public Empresa() {
    }

    public Empresa(Long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
