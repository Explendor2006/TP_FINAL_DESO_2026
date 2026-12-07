package ar.edu.utn.frsf.deso.evaluaciones.controller;

import ar.edu.utn.frsf.deso.evaluaciones.dto.CrearEvaluacionRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.EvaluacionResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ValidacionCandidatosResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ValidacionCompetenciasResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ValidarCandidatosRequest;
import ar.edu.utn.frsf.deso.evaluaciones.service.GestorEvaluacion;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para el Caso de Uso 25: Evaluar Candidatos.
 */
@RestController
@RequestMapping("/api/evaluaciones")
@Tag(name = "CU 25 - Evaluar Candidatos", description = "Validación de candidatos y puestos, creación de evaluaciones y exportación de claves a Excel")
public class EvaluacionController {

    private static final MediaType EXCEL_MEDIA_TYPE = MediaType.parseMediaType("application/vnd.ms-excel");

    private final GestorEvaluacion gestorEvaluacion;

    public EvaluacionController(GestorEvaluacion gestorEvaluacion) {
        this.gestorEvaluacion = gestorEvaluacion;
    }

    @PostMapping("/validar-candidatos")
    @Operation(summary = "CU 25 (Paso 6) - Validar que los candidatos no tengan cuestionarios activos o en proceso")
    public ResponseEntity<ValidacionCandidatosResponse> validarCandidatos(
            @Valid @RequestBody ValidarCandidatosRequest request) {
        return ResponseEntity.ok(gestorEvaluacion.validarCandidatos(request.idsCandidatos()));
    }

    @GetMapping("/puestos/{idPerfil}/validar-competencias")
    @Operation(summary = "CU 25 (Paso 9) - Validar que todas las competencias del puesto sean evaluables")
    public ResponseEntity<ValidacionCompetenciasResponse> validarCompetencias(@PathVariable Long idPerfil) {
        return ResponseEntity.ok(gestorEvaluacion.validarCompetencias(idPerfil));
    }

    @PostMapping
    @Operation(summary = "CU 25 (Pasos 11-13) - Iniciar evaluación generando cuestionarios y claves de 8 caracteres")
    public ResponseEntity<EvaluacionResponse> iniciarEvaluacion(
            @Valid @RequestBody CrearEvaluacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gestorEvaluacion.iniciarEvaluacion(request));
    }

    @GetMapping("/{idEvaluacion}")
    @Operation(summary = "Obtener detalle y claves generadas de una evaluación")
    public ResponseEntity<EvaluacionResponse> obtenerEvaluacion(@PathVariable Long idEvaluacion) {
        return ResponseEntity.ok(gestorEvaluacion.obtenerEvaluacion(idEvaluacion));
    }

    @GetMapping("/{idEvaluacion}/exportar-excel")
    @Operation(summary = "CU 25 (Pasos 14-18) - Exportar listado de candidatos y claves a archivo Excel (.xls)")
    public ResponseEntity<byte[]> exportarExcel(@PathVariable Long idEvaluacion) {
        GestorEvaluacion.ArchivoExportado archivo = gestorEvaluacion.exportarClavesExcel(idEvaluacion);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(EXCEL_MEDIA_TYPE);
        headers.setContentDisposition(ContentDisposition.attachment().filename(archivo.nombreArchivo()).build());
        return ResponseEntity.ok().headers(headers).body(archivo.contenido());
    }
}
