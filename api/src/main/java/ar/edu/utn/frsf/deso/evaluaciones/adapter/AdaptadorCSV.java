package ar.edu.utn.frsf.deso.evaluaciones.adapter;

import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.model.Candidato;
import ar.edu.utn.frsf.deso.evaluaciones.model.TipoDocumento;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Patrón Adapter: adapta la lectura de archivos CSV separados por punto y coma ({@code ;})
 * a la interfaz {@link IImportadorCandidatos} (CU 06).
 */
@Component
public class AdaptadorCSV implements IImportadorCandidatos {

    private static final int COLUMNAS_ESPERADAS = 11;

    @Override
    public List<Candidato> importarCSV(InputStream inputStream) {
        if (inputStream == null) {
            throw new BusinessException("Debe seleccionar un archivo CSV válido");
        }

        List<Candidato> candidatos = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null || header.isBlank()) {
                throw new BusinessException("El archivo CSV está vacío o no contiene cabecera");
            }

            String linea;
            int nroLinea = 1;
            while ((linea = reader.readLine()) != null) {
                nroLinea++;
                if (linea.isBlank()) {
                    continue;
                }
                candidatos.add(parsearLinea(linea, nroLinea));
            }
        } catch (IOException e) {
            throw new BusinessException("No se pudo leer el archivo CSV: " + e.getMessage());
        }

        if (candidatos.isEmpty()) {
            throw new BusinessException("El archivo CSV no contiene registros de candidatos");
        }
        return candidatos;
    }

    private Candidato parsearLinea(String linea, int nroLinea) {
        String[] cols = linea.split(";", -1);
        if (cols.length != COLUMNAS_ESPERADAS) {
            throw new BusinessException(
                    "Línea " + nroLinea + ": se esperaban " + COLUMNAS_ESPERADAS + " columnas separadas por ';'"
            );
        }

        String nroCandidato = exigirCampo(cols[0], "Nro candidato", nroLinea);
        String apellido = exigirCampo(cols[1], "Apellido", nroLinea).toUpperCase();
        String nombre = exigirCampo(cols[2], "Nombre", nroLinea).toUpperCase();
        String nroDocumento = exigirCampo(cols[3], "Nro documento", nroLinea);
        TipoDocumento tipoDocumento = parsearTipoDocumento(cols[4], nroLinea);
        LocalDate fechaNacimiento = parsearFecha(cols[5], nroLinea);
        String genero = exigirCampo(cols[6], "Género", nroLinea).toUpperCase();
        String nacionalidad = exigirCampo(cols[7], "Nacionalidad", nroLinea).toUpperCase();
        String email = exigirCampo(cols[8], "Email", nroLinea).toLowerCase();
        String escolaridad = exigirCampo(cols[9], "Escolaridad", nroLinea).toUpperCase();
        boolean eliminado = parsearBooleano(cols[10], nroLinea);

        Candidato c = new Candidato();
        c.setNroCandidato(nroCandidato);
        c.setApellido(apellido);
        c.setNombre(nombre);
        c.setNroDocumento(nroDocumento);
        c.setTipoDocumento(tipoDocumento);
        c.setFechaNacimiento(fechaNacimiento);
        c.setGenero(genero);
        c.setNacionalidad(nacionalidad);
        c.setEmail(email);
        c.setEscolaridad(escolaridad);
        c.setEliminado(eliminado);
        return c;
    }

    private static String exigirCampo(String valor, String campo, int nroLinea) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new BusinessException("Línea " + nroLinea + ": el campo '" + campo + "' es obligatorio");
        }
        return valor.trim();
    }

    private static TipoDocumento parsearTipoDocumento(String valor, int nroLinea) {
        String normalizado = exigirCampo(valor, "Tipo documento", nroLinea).toUpperCase();
        try {
            return TipoDocumento.valueOf(normalizado);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(
                    "Línea " + nroLinea + ": tipo de documento inválido '" + valor + "' (admitidos: DNI, LE, LC, PP)"
            );
        }
    }

    private static LocalDate parsearFecha(String valor, int nroLinea) {
        String texto = exigirCampo(valor, "Fecha de nacimiento", nroLinea);
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            throw new BusinessException(
                    "Línea " + nroLinea + ": fecha de nacimiento inválida '" + valor + "' (formato esperado aaaa-mm-dd)"
            );
        }
    }

    private static boolean parsearBooleano(String valor, int nroLinea) {
        String normalizado = exigirCampo(valor, "Eliminado", nroLinea).toUpperCase();
        if ("TRUE".equals(normalizado)) {
            return true;
        }
        if ("FALSE".equals(normalizado)) {
            return false;
        }
        throw new BusinessException(
                "Línea " + nroLinea + ": valor inválido para Eliminado '" + valor + "' (esperado True o False)"
        );
    }
}
