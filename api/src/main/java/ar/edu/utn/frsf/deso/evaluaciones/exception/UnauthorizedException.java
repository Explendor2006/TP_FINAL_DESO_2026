package ar.edu.utn.frsf.deso.evaluaciones.exception;

/**
 * Excepción lanzada cuando las credenciales o datos de acceso son inválidos.
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
