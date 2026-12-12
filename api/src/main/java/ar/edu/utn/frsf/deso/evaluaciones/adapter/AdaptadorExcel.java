package ar.edu.utn.frsf.deso.evaluaciones.adapter;

import ar.edu.utn.frsf.deso.evaluaciones.dto.CandidatoClaveDTO;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Implementación del patrón Adapter ({@link IExportadorResultados}) que genera libros
 * compatibles con Microsoft Excel y LibreOffice Calc en formato SpreadsheetML (.xls),
 * sin requerir dependencias externas adicionales.
 */
@Component
public class AdaptadorExcel implements IExportadorResultados {

    private static final DateTimeFormatter ARCHIVO_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm");

    @Override
    public byte[] exportarExcel(String nombreFuncion, List<CandidatoClaveDTO> candidatos) {
        String hoja = sanitizarNombreHoja(nombreFuncion);
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<?mso-application progid=\"Excel.Sheet\"?>\n");
        xml.append("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\"\n");
        xml.append("          xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">\n");
        xml.append("  <Styles>\n");
        xml.append("    <Style ss:ID=\"Header\">\n");
        xml.append("      <Font ss:Bold=\"1\"/>\n");
        xml.append("      <Interior ss:Color=\"#E2E8F0\" ss:Pattern=\"Solid\"/>\n");
        xml.append("    </Style>\n");
        xml.append("  </Styles>\n");
        xml.append("  <Worksheet ss:Name=\"").append(escaparXml(hoja)).append("\">\n");
        xml.append("    <Table>\n");
        xml.append("      <Row>\n");
        agregarCeldaHeader(xml, "Apellido");
        agregarCeldaHeader(xml, "Nombre");
        agregarCeldaHeader(xml, "Tipo Documento");
        agregarCeldaHeader(xml, "Nro. Documento");
        agregarCeldaHeader(xml, "Clave de Ingreso");
        xml.append("      </Row>\n");

        if (candidatos != null) {
            for (CandidatoClaveDTO c : candidatos) {
                xml.append("      <Row>\n");
                agregarCeldaTexto(xml, c.apellido());
                agregarCeldaTexto(xml, c.nombre());
                agregarCeldaTexto(xml, c.tipoDocumento());
                agregarCeldaTexto(xml, c.nroDocumento());
                agregarCeldaTexto(xml, c.claveIngreso());
                xml.append("      </Row>\n");
            }
        }

        xml.append("    </Table>\n");
        xml.append("  </Worksheet>\n");
        xml.append("</Workbook>\n");
        return xml.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String generarNombreArchivo(String nombreFuncion, LocalDateTime fecha) {
        LocalDateTime ref = fecha != null ? fecha : LocalDateTime.now();
        String normalizado = Normalizer.normalize(nombreFuncion != null ? nombreFuncion : "Evaluacion", Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replaceAll("[^A-Za-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        if (normalizado.isBlank()) {
            normalizado = "Evaluacion";
        }
        return ARCHIVO_FMT.format(ref) + "-" + normalizado + ".xls";
    }

    private static String sanitizarNombreHoja(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "Candidatos";
        }
        String limpio = nombre.replaceAll("[\\\\/?*\\[\\]:]", " ").trim();
        return limpio.length() > 31 ? limpio.substring(0, 31) : limpio;
    }

    private static void agregarCeldaHeader(StringBuilder xml, String valor) {
        xml.append("        <Cell ss:StyleID=\"Header\"><Data ss:Type=\"String\">")
                .append(escaparXml(valor))
                .append("</Data></Cell>\n");
    }

    private static void agregarCeldaTexto(StringBuilder xml, String valor) {
        xml.append("        <Cell><Data ss:Type=\"String\">")
                .append(escaparXml(valor != null ? valor : ""))
                .append("</Data></Cell>\n");
    }

    private static String escaparXml(String texto) {
        return texto
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
