package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.adapter.IImportadorCandidatos;
import ar.edu.utn.frsf.deso.evaluaciones.dao.ICandidatoDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.CandidatoResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ImportacionCandidatosResponse;
import ar.edu.utn.frsf.deso.evaluaciones.model.Candidato;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de negocio responsable de la importación y consulta de candidatos (CU 06).
 */
@Service
public class GestorCandidatos {

    private final ICandidatoDAO candidatoDAO;
    private final IImportadorCandidatos importadorCandidatos;

    public GestorCandidatos(ICandidatoDAO candidatoDAO, IImportadorCandidatos importadorCandidatos) {
        this.candidatoDAO = candidatoDAO;
        this.importadorCandidatos = importadorCandidatos;
    }

    /**
     * Importa candidatos desde un CSV separado por ';' usando {@code nroCandidato} como clave única (CU 06).
     *
     * @param csvStream flujo del archivo CSV a procesar
     * @return estadísticas de candidatos creados, actualizados y eliminados
     */
    @Transactional
    public ImportacionCandidatosResponse importarCandidatos(InputStream csvStream) {
        List<Candidato> candidatos = importadorCandidatos.importarCSV(csvStream);

        int creados = 0;
        int actualizados = 0;
        int eliminados = 0;

        for (Candidato candidato : candidatos) {
            Optional<Candidato> existente = candidatoDAO.buscarPorNroCandidato(candidato.getNroCandidato());
            if (existente.isEmpty()) {
                candidatoDAO.insertar(candidato);
                if (candidato.estaEliminado()) {
                    eliminados++;
                } else {
                    creados++;
                }
            } else {
                candidatoDAO.actualizar(candidato);
                if (candidato.estaEliminado()) {
                    eliminados++;
                } else {
                    actualizados++;
                }
            }
        }

        return new ImportacionCandidatosResponse(creados, actualizados, eliminados, candidatos.size());
    }

    public List<CandidatoResponse> listarCandidatos() {
        return candidatoDAO.listarTodos().stream()
                .map(CandidatoResponse::fromModel)
                .toList();
    }

    public List<CandidatoResponse> buscarCandidatos(String apellido, String nombre, String nroCandidato) {
        String fApellido = isBlank(apellido) ? null : apellido.trim();
        String fNombre = isBlank(nombre) ? null : nombre.trim();
        String fNro = isBlank(nroCandidato) ? null : nroCandidato.trim();
        return candidatoDAO.buscarPorCriterios(fApellido, fNombre, fNro).stream()
                .map(CandidatoResponse::fromModel)
                .toList();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
