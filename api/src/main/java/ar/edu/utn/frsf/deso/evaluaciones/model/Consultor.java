package ar.edu.utn.frsf.deso.evaluaciones.model;

/**
 * Usuario con rol Consultor de Recursos Humanos.
 */
public class Consultor extends Usuario {
    private String legajo;
    private String area;

    public Consultor() {
    }

    public Consultor(Long id, String usuario, String nombre, String apellido, String email, Boolean activo,
                     String legajo, String area) {
        super(id, usuario, nombre, apellido, email, activo);
        this.legajo = legajo;
        this.area = area;
    }

    public String getLegajo() { return legajo; }
    public void setLegajo(String legajo) { this.legajo = legajo; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
}
