package es.meseta.erp.ventas.exception;

/**
 * Recurso inexistente en Ventas o en un servicio externo.
 * Se traducirá a HTTP 404.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String message) {
        super(message);
    }
}
