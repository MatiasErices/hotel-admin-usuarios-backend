package cl.duoc.hoteladmin.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;

/**
 * Pruebas de generación y verificación de tokens JWT.
 */
class JwtServiceTest {

    private static final String SECRETO =
            "EulNZtps/tkirEIK+PHXSniNAJKHgs8iA+iY6FbxFndS551VqDX1hSQF+lcASz/qvHrF6j+6KWCQwhG0xKb2Zw==";

    @Test
    void tokenGenerado_seValidaYDevuelveElCorreo() {
        JwtService jwtService = new JwtService(SECRETO, 3600000);

        String token = jwtService.generarToken("admin@hotel.cl", "ADMIN", "Administrador");

        assertEquals("admin@hotel.cl", jwtService.obtenerCorreo(token));
    }

    @Test
    void tokenModificado_esRechazado() {
        JwtService jwtService = new JwtService(SECRETO, 3600000);
        String token = jwtService.generarToken("admin@hotel.cl", "ADMIN", "Administrador");

        // Se altera la firma (última parte del token)
        String tokenAlterado = token.substring(0, token.length() - 4) + "abcd";

        assertThrows(JwtException.class, () -> jwtService.obtenerCorreo(tokenAlterado));
    }

    @Test
    void tokenVencido_esRechazado() {
        // Duración negativa: el token nace ya vencido
        JwtService jwtService = new JwtService(SECRETO, -1000);
        String token = jwtService.generarToken("admin@hotel.cl", "ADMIN", "Administrador");

        assertThrows(ExpiredJwtException.class, () -> jwtService.obtenerCorreo(token));
    }
}
