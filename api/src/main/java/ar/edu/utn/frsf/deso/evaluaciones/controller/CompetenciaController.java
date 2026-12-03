package ar.edu.utn.frsf.deso.evaluaciones.controller;

import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaCompetenciaRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaFactorRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.CompetenciaResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.FactorResponse;
import ar.edu.utn.frsf.deso.evaluaciones.service.GestorCompetencias;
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
 * Controlador REST para Competencias (CU 13) y Factores (CU 17).
 */
@RestController
@RequestMapping("/api")
@Tag(name = "CU 13 y 17 - Competencias y Factores", description = "Gestión del catálogo de competencias y factores")
public class CompetenciaController {

    private final GestorCompetencias gestorCompetencias;

    public CompetenciaController(GestorCompetencias gestorCompetencias) {
        this.gestorCompetencias = gestorCompetencias;
    }

    @GetMapping("/competencias")
    @Operation(summary = "Listar o buscar competencias activas")
    public ResponseEntity<List<CompetenciaResponse>> listarCompetencias(
            @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(gestorCompetencias.buscarCompetencias(nombre));
    }

    @PostMapping("/competencias")
    @Operation(summary = "CU 13 - Dar de alta competencia")
    public ResponseEntity<CompetenciaResponse> altaCompetencia(@Valid @RequestBody AltaCompetenciaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gestorCompetencias.altaCompetencia(request));
    }

    @GetMapping("/competencias/{id}/factores")
    @Operation(summary = "Listar factores activos de una competencia")
    public ResponseEntity<List<FactorResponse>> listarFactoresDeCompetencia(@PathVariable Long id) {
        return ResponseEntity.ok(gestorCompetencias.obtenerFactoresPorCompetencia(id));
    }

    @GetMapping("/factores")
    @Operation(summary = "Buscar factores activos por competencia y nombre de factor")
    public ResponseEntity<List<FactorResponse>> buscarFactores(
            @RequestParam(required = false) String competencia,
            @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(gestorCompetencias.buscarFactores(competencia, nombre));
    }

    @PostMapping("/factores")
    @Operation(summary = "CU 17 - Dar de alta factor")
    public ResponseEntity<FactorResponse> altaFactor(@Valid @RequestBody AltaFactorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gestorCompetencias.altaFactor(request));
    }
}
