package ar.edu.utn.frsf.deso.evaluaciones.controller;

import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaPreguntaRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ModificarPreguntaRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.PreguntaResponse;
import ar.edu.utn.frsf.deso.evaluaciones.service.GestorPreguntas;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST para Gestión, Alta, Modificación y Baja Lógica de Preguntas (CU 20, 21, 22 y 23).
 */
@RestController
@RequestMapping("/api/preguntas")
@Tag(name = "CU 20-23 - Banco de Preguntas", description = "Gestión, alta, modificación y baja lógica de preguntas")
public class PreguntaController {

    private final GestorPreguntas gestorPreguntas;

    public PreguntaController(GestorPreguntas gestorPreguntas) {
        this.gestorPreguntas = gestorPreguntas;
    }

    @GetMapping
    @Operation(summary = "CU 20 - Buscar preguntas activas por competencia, factor y/o nombre")
    public ResponseEntity<List<PreguntaResponse>> buscarPreguntas(
            @RequestParam(required = false) String competencia,
            @RequestParam(required = false) String factor,
            @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(gestorPreguntas.buscarPreguntas(competencia, factor, nombre));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una pregunta por ID")
    public ResponseEntity<PreguntaResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(gestorPreguntas.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "CU 21 - Dar de alta pregunta")
    public ResponseEntity<PreguntaResponse> altaPregunta(@Valid @RequestBody AltaPreguntaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gestorPreguntas.altaPregunta(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "CU 22 - Modificar pregunta")
    public ResponseEntity<PreguntaResponse> modificarPregunta(
            @PathVariable Long id,
            @Valid @RequestBody ModificarPreguntaRequest request) {
        return ResponseEntity.ok(gestorPreguntas.modificarPregunta(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "CU 23 - Dar de baja lógica una pregunta (con registro de auditoría)")
    public ResponseEntity<Void> bajaPregunta(
            @PathVariable Long id,
            @RequestParam(required = false) Long idUsuario) {
        gestorPreguntas.bajaPregunta(id, idUsuario);
        return ResponseEntity.noContent().build();
    }
}
