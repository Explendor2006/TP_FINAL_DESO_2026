package ar.edu.utn.frsf.deso.evaluaciones.service;

import ar.edu.utn.frsf.deso.evaluaciones.dao.IGrupoOpcionRespuestaDAO;
import ar.edu.utn.frsf.deso.evaluaciones.dto.AltaGrupoOpcionRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.GrupoOpcionResponse;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ItemOpcionRequest;
import ar.edu.utn.frsf.deso.evaluaciones.dto.ItemOpcionResponse;
import ar.edu.utn.frsf.deso.evaluaciones.exception.BusinessException;
import ar.edu.utn.frsf.deso.evaluaciones.exception.ResourceNotFoundException;
import ar.edu.utn.frsf.deso.evaluaciones.model.GrupoOpcionRespuesta;
import ar.edu.utn.frsf.deso.evaluaciones.model.ItemOpcionRespuesta;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Servicio de negocio para gestión y alta de grupos de opciones de respuesta (CU 24 y CU 29).
 */
@Service
public class GestorOpcionesRespuesta {

    private final IGrupoOpcionRespuestaDAO grupoOpcionDAO;

    public GestorOpcionesRespuesta(IGrupoOpcionRespuestaDAO grupoOpcionDAO) {
        this.grupoOpcionDAO = grupoOpcionDAO;
    }

    /**
     * Busca grupos de opciones de respuesta activos por nombre (criterio "contiene").
     * Si el filtro es nulo o vacío, devuelve todos los grupos activos.
     */
    public List<GrupoOpcionResponse> buscarPorNombre(String nombre) {
        return grupoOpcionDAO.buscarPorNombre(nombre).stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Obtiene un grupo de opciones de respuesta por su identificador.
     */
    public GrupoOpcionResponse obtenerPorId(Long id) {
        GrupoOpcionRespuesta grupo = grupoOpcionDAO.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grupo de opciones de respuesta no encontrado"));
        return toResponse(grupo);
    }

    /**
     * Da de alta un nuevo grupo de opciones de respuesta validando unicidad de nombre,
     * orden consecutivo (1..N) y descripciones únicas dentro del grupo (CU 29).
     */
    public GrupoOpcionResponse altaGrupoOpcion(AltaGrupoOpcionRequest request) {
        String nombreNorm = normalizar(request.nombre());
        String descripcionNorm = normalizar(request.descripcion());

        if (grupoOpcionDAO.existePorNombre(nombreNorm)) {
            throw new BusinessException("Ya existe un grupo de opciones de respuesta con el nombre '" + nombreNorm + "'");
        }

        List<ItemOpcionRequest> itemsOrdenados = request.items().stream()
                .sorted(Comparator.comparing(ItemOpcionRequest::orden))
                .toList();

        validarItems(itemsOrdenados);

        GrupoOpcionRespuesta grupo = new GrupoOpcionRespuesta();
        grupo.setNombre(nombreNorm);
        grupo.setDescripcion(descripcionNorm);
        grupo.setActivo(true);
        grupo.setItems(itemsOrdenados.stream()
                .map(req -> {
                    ItemOpcionRespuesta item = new ItemOpcionRespuesta();
                    item.setOrden(req.orden());
                    item.setDescripcion(normalizar(req.descripcion()));
                    return item;
                })
                .toList());

        grupoOpcionDAO.insertar(grupo);
        return toResponse(grupo);
    }

    private void validarItems(List<ItemOpcionRequest> itemsOrdenados) {
        Set<String> descripciones = new HashSet<>();
        for (int i = 0; i < itemsOrdenados.size(); i++) {
            ItemOpcionRequest item = itemsOrdenados.get(i);
            int ordenEsperado = i + 1;
            if (!Integer.valueOf(ordenEsperado).equals(item.orden())) {
                throw new BusinessException(
                        "El orden de visualización de los ítems debe ser consecutivo comenzando en 1 (esperado "
                                + ordenEsperado + ", recibido " + item.orden() + ")");
            }
            String descNorm = normalizar(item.descripcion());
            if (!descripciones.add(descNorm)) {
                throw new BusinessException(
                        "La descripción '" + descNorm + "' está repetida dentro del grupo de opciones");
            }
        }
    }

    private GrupoOpcionResponse toResponse(GrupoOpcionRespuesta grupo) {
        List<ItemOpcionResponse> items = grupo.getItems().stream()
                .sorted(Comparator.comparing(ItemOpcionRespuesta::getOrden))
                .map(i -> new ItemOpcionResponse(i.getId(), i.getOrden(), i.getDescripcion()))
                .toList();
        return new GrupoOpcionResponse(
                grupo.getId(),
                grupo.getNombre(),
                grupo.getDescripcion(),
                grupo.getActivo(),
                items
        );
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}
