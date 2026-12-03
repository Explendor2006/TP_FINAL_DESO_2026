package ar.edu.utn.frsf.deso.evaluaciones.model;

/**
 * Representa un usuario del sistema (base para Consultor y Administrador).
 */
public class Usuario {
    private Long id;
    private String usuario;
    private String passwordHash;
    private String nombre;
    private String apellido;
    private String email;
    private Boolean activo;

    public Usuario() {
    }

    public Usuario(Long id, String usuario, String nombre, String apellido, String email, Boolean activo) {
        this.id = id;
        this.usuario = usuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.activo = activo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public boolean estaActivo() {
        return Boolean.TRUE.equals(activo);
    }
}
