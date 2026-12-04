package cl.duoc.hoteladmin.dto;

/**
 * Respuesta del login y de la renovación de token.
 * tipo = "Bearer"; expiraEnMs = duración del token en milisegundos.
 */
public record LoginResponse(
        String token,
        String tipo,
        long expiraEnMs,
        UsuarioResponse usuario
) {
}
