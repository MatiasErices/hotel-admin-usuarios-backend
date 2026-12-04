package cl.duoc.hoteladmin.exception;

/** Se transforma en HTTP 409 (Conflict). */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
