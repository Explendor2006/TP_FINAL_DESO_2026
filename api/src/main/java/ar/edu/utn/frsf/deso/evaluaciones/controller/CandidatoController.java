package ar.edu.utn.frsf.deso.evaluaciones.controller;

import ar.edu.utn.frsf.deso.evaluaciones.dto.CandidatoResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ImportacionCandidatosResponse;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.service.GestorCandidatos;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * Controlador REST para consulta e importación CSV de candidatos (CU 06).
 */
@RestController
@RequestMapping("/api/candidatos")
@Tag(name = "CU 06 - Candidatos", description = "Importación CSV y búsqueda de candidatos")
public class CandidatoController {

    private final GestorCandidatos gestorCandidatos;

    public CandidatoController(GestorCandidatos gestorCandidatos) {
        this.gestorCandidatos = gestorCandidatos;
    }

    @GetMapping
    @Operation(summary = "Listar o buscar candidatos activos")
    public ResponseEntity<List<CandidatoResponse>> buscarCandidatos(
            @RequestParam(required = false) String apellido,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String nroCandidato) {
        if (apellido == null && nombre == null && nroCandidato == null) {
            return ResponseEntity.ok(gestorCandidatos.listarCandidatos());
        }
        return ResponseEntity.ok(gestorCandidatos.buscarCandidatos(apellido, nombre, nroCandidato));
    }

    @PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "CU 06 - Importar candidatos desde archivo CSV separado por ';'")
    public ResponseEntity<ImportacionCandidatosResponse> importarCandidatos(
            @RequestParam("archivo") MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new BusinessException("Debe seleccionar un archivo CSV con datos para importar");
        }
        try {
            return ResponseEntity.ok(gestorCandidatos.importarCandidatos(archivo.getInputStream()));
        } catch (IOException e) {
            throw new BusinessException("No se pudo procesar el archivo cargado: " + e.getMessage());
        }
    }
}
