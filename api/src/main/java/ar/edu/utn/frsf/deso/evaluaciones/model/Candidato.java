package ar.edu.utn.frsf.deso.evaluaciones.model;

import java.time.LocalDate;

/**
 * Candidato postulado o importado para ser evaluado en un puesto.
 */
public class Candidato {
    private Long id;
    private String nroCandidato;
    private String apellido;
    private String nombre;
    private TipoDocumento tipoDocumento;
    private String nroDocumento;
    private LocalDate fechaNacimiento;
    private String genero;
    private String nacionalidad;
    private String email;
    private String escolaridad;
    private Boolean eliminado;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNroCandidato() { return nroCandidato; }
    public void setNroCandidato(String nroCandidato) { this.nroCandidato = nroCandidato; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(TipoDocumento tipoDocumento) { this.tipoDocumento = tipoDocumento; }

    public String getNroDocumento() { return nroDocumento; }
    public void setNroDocumento(String nroDocumento) { this.nroDocumento = nroDocumento; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public String getNacionalidad() { return nacionalidad; }
    public void setNacionalidad(String nacionalidad) { this.nacionalidad = nacionalidad; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEscolaridad() { return escolaridad; }
    public void setEscolaridad(String escolaridad) { this.escolaridad = escolaridad; }

    public Boolean getEliminado() { return eliminado; }
    public void setEliminado(Boolean eliminado) { this.eliminado = eliminado; }

    public String nombreCompleto() {
        return apellido + ", " + nombre;
    }

    public String getDocumento() {
        return tipoDocumento + " " + nroDocumento;
    }

    public boolean estaEliminado() {
        return Boolean.TRUE.equals(eliminado);
    }
}
