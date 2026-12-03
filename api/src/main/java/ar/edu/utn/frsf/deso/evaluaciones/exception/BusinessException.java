package ar.edu.utn.frsf.deso.evaluaciones.exception;

/**
 * Excepción para violaciones a reglas de negocio o validaciones de dominio.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
