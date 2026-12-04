package cl.duoc.hoteladmin.exception;

/** Se transforma en HTTP 401 (Unauthorized). */
public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
