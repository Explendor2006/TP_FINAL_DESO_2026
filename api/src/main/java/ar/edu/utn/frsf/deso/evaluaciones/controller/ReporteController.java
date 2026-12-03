package ar.edu.utn.frsf.deso.evaluaciones.controller;

import ar.edu.utn.frsf.deso.evaluaciones.dto.EvaluacionResumenDTO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.OrdenMeritoResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.PuestoResumenOrdenMeritoDTO;
import ar.edu.utn.frsf.deso.evaluaciones.service.GestorReportes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST para el Caso de Uso 28: Emitir Orden de Mérito.
 */
@RestController
@RequestMapping("/api/reportes")
@Tag(name = "CU 28 - Orden de Mérito", description = "Búsqueda de puestos evaluados y emisión de reportes de Orden de Mérito")
public class ReporteController {

    private final GestorReportes gestorReportes;

    public ReporteController(GestorReportes gestorReportes) {
        this.gestorReportes = gestorReportes;
    }

    @GetMapping("/puestos")
    @Operation(summary = "CU 28 (Paso 3) - Buscar puestos con cantidad de candidatos y evaluaciones completas")
    public ResponseEntity<List<PuestoResumenOrdenMeritoDTO>> buscarPuestos(
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String empresa) {
        return ResponseEntity.ok(gestorReportes.buscarPuestos(codigo, nombre, empresa));
    }

    @GetMapping("/puestos/{idPerfil}/evaluaciones")
    @Operation(summary = "CU 28 (Paso 6) - Obtener evaluaciones asociadas a un puesto")
    public ResponseEntity<List<EvaluacionResumenDTO>> obtenerEvaluaciones(@PathVariable Long idPerfil) {
        return ResponseEntity.ok(gestorReportes.obtenerEvaluacionesPorPuesto(idPerfil));
    }

    @GetMapping("/orden-merito")
    @Operation(summary = "CU 28 (Paso 7) - Emitir Orden de Mérito para un puesto y una o más evaluaciones (o TODAS)")
    public ResponseEntity<OrdenMeritoResponse> emitirOrdenMerito(
            @RequestParam Long idPerfil,
            @RequestParam(required = false) List<Long> idsEvaluaciones,
            @RequestParam(required = false, defaultValue = "PUNTAJE_TOTAL") String criterio) {
        return ResponseEntity.ok(gestorReportes.emitirOrdenMerito(idPerfil, idsEvaluaciones, criterio));
    }
}
