package ar.edu.utn.frsf.deso.evaluaciones.model;

/**
 * Usuario con rol Administrador del sistema.
 */
public class Administrador extends Usuario {
    private String nivel;

    public Administrador() {
    }

    public Administrador(Long id, String usuario, String nombre, String apellido, String email, Boolean activo,
                         String nivel) {
        super(id, usuario, nombre, apellido, email, activo);
        this.nivel = nivel;
    }

    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
}
