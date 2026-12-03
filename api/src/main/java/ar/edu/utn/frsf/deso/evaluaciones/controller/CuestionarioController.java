package ar.edu.utn.frsf.deso.evaluaciones.controller;

import ar.edu.utn.frsf.deso.evaluaciones.dto.CuestionarioEstadoResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ResponderBloqueRequest;
import ar.edu.utn.frsf.deso.evaluaciones.service.GestorCuestionario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para el Caso de Uso 26: Completar Cuestionario.
 */
@RestController
@RequestMapping("/api/cuestionarios")
@Tag(name = "CU 26 - Completar Cuestionario", description = "Instrucciones, wizard por bloques y cálculo de resultados del candidato")
public class CuestionarioController {

    private final GestorCuestionario gestorCuestionario;

    public CuestionarioController(GestorCuestionario gestorCuestionario) {
        this.gestorCuestionario = gestorCuestionario;
    }

    @GetMapping("/{idCuestionario}")
    @Operation(summary = "CU 26 - Obtener estado actual, instrucciones o retomar bloque pendiente del cuestionario")
    public ResponseEntity<CuestionarioEstadoResponse> obtenerEstado(
            @PathVariable Long idCuestionario,
            @RequestParam(defaultValue = "true") boolean registrarAcceso) {
        return ResponseEntity.ok(gestorCuestionario.obtenerEstadoActual(idCuestionario, registrarAcceso));
    }

    @PostMapping("/{idCuestionario}/iniciar")
    @Operation(summary = "CU 26 - Aceptar instrucciones, generar bloques aleatorios e iniciar cuestionario")
    public ResponseEntity<CuestionarioEstadoResponse> iniciar(@PathVariable Long idCuestionario) {
        return ResponseEntity.ok(gestorCuestionario.iniciarCuestionario(idCuestionario));
    }

    @PostMapping("/{idCuestionario}/bloques/{idBloque}/responder")
    @Operation(summary = "CU 26 - Guardar respuestas del bloque actual y avanzar (o finalizar y calcular resultado)")
    public ResponseEntity<CuestionarioEstadoResponse> responderBloque(
            @PathVariable Long idCuestionario,
            @PathVariable Long idBloque,
            @Valid @RequestBody ResponderBloqueRequest request) {
        return ResponseEntity.ok(gestorCuestionario.responderBloque(idCuestionario, idBloque, request));
    }
}
