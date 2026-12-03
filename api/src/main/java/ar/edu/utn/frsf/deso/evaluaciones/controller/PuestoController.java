package ar.edu.utn.frsf.deso.evaluaciones.controller;

import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaPuestoRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.EmpresaResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.PuestoResponse;
import ar.edu.utn.frsf.deso.evaluaciones.service.GestorPuestos;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST para Empresas y Puestos o Funciones (CU 09).
 */
@RestController
@RequestMapping("/api")
@Tag(name = "CU 09 - Puestos", description = "Gestión de puestos o funciones y empresas asociadas")
public class PuestoController {

    private final GestorPuestos gestorPuestos;

    public PuestoController(GestorPuestos gestorPuestos) {
        this.gestorPuestos = gestorPuestos;
    }

    @GetMapping("/empresas")
    @Operation(summary = "Listar empresas registradas")
    public ResponseEntity<List<EmpresaResponse>> listarEmpresas() {
        return ResponseEntity.ok(gestorPuestos.listarEmpresas());
    }

    @GetMapping("/puestos")
    @Operation(summary = "Listar puestos activos con sus competencias requeridas")
    public ResponseEntity<List<PuestoResponse>> listarPuestos() {
        return ResponseEntity.ok(gestorPuestos.listarPuestosActivos());
    }

    @PostMapping("/puestos")
    @Operation(summary = "CU 09 - Dar de alta puesto o función")
    public ResponseEntity<PuestoResponse> altaPuesto(@Valid @RequestBody AltaPuestoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gestorPuestos.altaPuesto(request));
    }
}
