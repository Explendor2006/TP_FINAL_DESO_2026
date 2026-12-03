package ar.edu.utn.frsf.deso.evaluaciones.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Endpoint de verificación de estado de la API.
 */
@RestController
@RequestMapping("/api/health")
@Tag(name = "Sistema", description = "Verificación de disponibilidad del servicio")
public class HealthController {

    @GetMapping
    @Operation(summary = "Verificar estado del backend")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "evaluaciones-api",
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
