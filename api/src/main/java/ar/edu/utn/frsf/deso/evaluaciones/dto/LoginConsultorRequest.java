package ar.edu.utn.frsf.deso.evaluaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Solicitud de inicio de sesión para un usuario consultor (CU 01 - Flujo Principal).
 */
public record LoginConsultorRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(max = 15, message = "El nombre de usuario no puede superar los 15 caracteres")
        String usuario,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(max = 20, message = "La contraseña no puede superar los 20 caracteres")
        String password
) {
}
