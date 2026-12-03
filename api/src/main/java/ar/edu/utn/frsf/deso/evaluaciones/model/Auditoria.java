package ar.edu.utn.frsf.deso.evaluaciones.model;

import java.time.LocalDateTime;

/**
 * Registro de auditoría de acciones relevantes sobre entidades del sistema.
 */
public class Auditoria {
    private Long id;
    private Long idUsuario;
    private LocalDateTime fechaHora;
    private String accion;
    private String entidad;
    private String detalle;

    public Auditoria() {
    }

    public Auditoria(Long idUsuario, LocalDateTime fechaHora, String accion, String entidad, String detalle) {
        this.idUsuario = idUsuario;
        this.fechaHora = fechaHora;
        this.accion = accion;
        this.entidad = entidad;
        this.detalle = detalle;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }

    public String getEntidad() { return entidad; }
    public void setEntidad(String entidad) { this.entidad = entidad; }

    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }

    public String getDescripcion() {
        return String.format("[%s] %s - %s", fechaHora, accion, entidad);
    }
}
