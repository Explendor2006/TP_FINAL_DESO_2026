package ar.edu.utn.frsf.deso.evaluaciones.controller;

import ar.edu.utn.frsf.deso.evaluaciones.dto.AuthResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.LoginCandidatoRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.LoginConsultorRequest;
import ar.edu.utn.frsf.deso.evaluaciones.service.GestorAutenticacion;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para el Caso de Uso 01: Autenticar Usuario.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "CU 01 - Autenticación", description = "Autenticación de consultores y candidatos")
public class AuthController {

    private final GestorAutenticacion gestorAutenticacion;

    public AuthController(GestorAutenticacion gestorAutenticacion) {
        this.gestorAutenticacion = gestorAutenticacion;
    }

    @PostMapping("/consultor")
    @Operation(summary = "Autenticar usuario consultor",
            description = "Valida identificador (máx. 15 caracteres, normalizado a mayúsculas) y contraseña (máx. 20 caracteres).")
    public ResponseEntity<AuthResponse> autenticarConsultor(@Valid @RequestBody LoginConsultorRequest request) {
        return ResponseEntity.ok(
                gestorAutenticacion.autenticarConsultor(request.usuario(), request.password())
        );
    }

    @PostMapping("/candidato")
    @Operation(summary = "Autenticar candidato para cuestionario",
            description = "Valida tipo/número de documento y clave de ingreso contra un cuestionario ACTIVO o EN_PROCESO.")
    public ResponseEntity<AuthResponse> autenticarCandidato(@Valid @RequestBody LoginCandidatoRequest request) {
        return ResponseEntity.ok(
                gestorAutenticacion.autenticarCandidato(
                        request.tipoDocumento(),
                        request.nroDocumento(),
                        request.clave()
                )
        );
    }
}
