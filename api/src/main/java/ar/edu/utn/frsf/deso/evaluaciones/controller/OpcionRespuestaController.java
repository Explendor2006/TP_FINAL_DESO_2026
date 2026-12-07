package ar.edu.utn.frsf.deso.evaluaciones.controller;

import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaGrupoOpcionRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.GrupoOpcionResponse;
import ar.edu.utn.frsf.deso.evaluaciones.service.GestorOpcionesRespuesta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST para Gestión (CU 24) y Alta (CU 29) de Opciones de Respuesta.
 */
@RestController
@RequestMapping("/api/opciones-respuesta")
@Tag(name = "CU 24 y 29 - Opciones de Respuesta", description = "Gestión y alta de plantillas de opciones de respuesta")
public class OpcionRespuestaController {

    private final GestorOpcionesRespuesta gestorOpcionesRespuesta;

    public OpcionRespuestaController(GestorOpcionesRespuesta gestorOpcionesRespuesta) {
        this.gestorOpcionesRespuesta = gestorOpcionesRespuesta;
    }

    @GetMapping
    @Operation(summary = "CU 24 - Buscar grupos de opciones de respuesta por nombre (criterio contiene)")
    public ResponseEntity<List<GrupoOpcionResponse>> buscarPorNombre(
            @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(gestorOpcionesRespuesta.buscarPorNombre(nombre));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un grupo de opciones de respuesta por ID")
    public ResponseEntity<GrupoOpcionResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(gestorOpcionesRespuesta.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "CU 29 - Dar de alta grupo de opciones de respuesta")
    public ResponseEntity<GrupoOpcionResponse> altaGrupoOpcion(
            @Valid @RequestBody AltaGrupoOpcionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(gestorOpcionesRespuesta.altaGrupoOpcion(request));
    }
}
