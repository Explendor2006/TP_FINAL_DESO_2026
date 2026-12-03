package ar.edu.utn.frsf.deso.evaluaciones.dto;

import ar.edu.utn.frsf.deso.evaluaciones.model.TipoDocumento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Solicitud de inicio de sesión para un candidato que rinde cuestionario (CU 01 - Flujo Alternativo 3.A).
 */
public record LoginCandidatoRequest(
        @NotNull(message = "El tipo de documento es obligatorio")
        TipoDocumento tipoDocumento,

        @NotBlank(message = "El número de documento es obligatorio")
        @Size(max = 30, message = "El número de documento es demasiado largo")
        String nroDocumento,

        @NotBlank(message = "La clave de ingreso es obligatoria")
        @Size(max = 20, message = "La clave de ingreso es demasiado larga")
        String clave
) {
}
