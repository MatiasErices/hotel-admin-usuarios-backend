package cl.duoc.hoteladmin.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import cl.duoc.hoteladmin.dto.LoginRequest;
import cl.duoc.hoteladmin.dto.LoginResponse;
import cl.duoc.hoteladmin.exception.CredencialesInvalidasException;
import cl.duoc.hoteladmin.model.Rol;
import cl.duoc.hoteladmin.model.Usuario;
import cl.duoc.hoteladmin.repository.UsuarioRepository;
import cl.duoc.hoteladmin.security.JwtService;

/**
 * Pruebas unitarias del login.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private Usuario admin() {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Administrador");
        u.setCorreo("admin@hotel.cl");
        u.setPassword("HASH");
        u.setRol(Rol.ADMIN);
        return u;
    }

    @Test
    void login_conCredencialesCorrectas_devuelveToken() {
        when(usuarioRepository.findByCorreo("admin@hotel.cl")).thenReturn(Optional.of(admin()));
        when(passwordEncoder.matches("Admin2026", "HASH")).thenReturn(true);
        when(jwtService.generarToken("admin@hotel.cl", "ADMIN", "Administrador")).thenReturn("TOKEN_JWT");
        when(jwtService.getExpiracionMs()).thenReturn(3600000L);

        LoginResponse respuesta = authService.login(new LoginRequest(" Admin@Hotel.cl ", "Admin2026"));

        assertEquals("TOKEN_JWT", respuesta.token());
        assertEquals("Bearer", respuesta.tipo());
        assertEquals(Rol.ADMIN, respuesta.usuario().rol());
    }

    @Test
    void login_conPasswordIncorrecta_lanzaCredencialesInvalidas() {
        when(usuarioRepository.findByCorreo("admin@hotel.cl")).thenReturn(Optional.of(admin()));
        when(passwordEncoder.matches("mala", "HASH")).thenReturn(false);

        CredencialesInvalidasException ex = assertThrows(CredencialesInvalidasException.class,
                () -> authService.login(new LoginRequest("admin@hotel.cl", "mala")));

        assertEquals("Correo o contraseña incorrectos", ex.getMessage());
        verify(jwtService, never()).generarToken(anyString(), anyString(), anyString());
    }

    @Test
    void login_conCorreoInexistente_lanzaElMismoMensaje() {
        when(usuarioRepository.findByCorreo("nadie@hotel.cl")).thenReturn(Optional.empty());

        CredencialesInvalidasException ex = assertThrows(CredencialesInvalidasException.class,
                () -> authService.login(new LoginRequest("nadie@hotel.cl", "loquesea")));

        assertEquals("Correo o contraseña incorrectos", ex.getMessage());
        verify(passwordEncoder, never()).matches(any(), any());
    }
}
