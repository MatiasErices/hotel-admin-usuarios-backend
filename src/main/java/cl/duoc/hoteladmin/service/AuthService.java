package cl.duoc.hoteladmin.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.duoc.hoteladmin.dto.LoginRequest;
import cl.duoc.hoteladmin.dto.LoginResponse;
import cl.duoc.hoteladmin.dto.UsuarioResponse;
import cl.duoc.hoteladmin.exception.CredencialesInvalidasException;
import cl.duoc.hoteladmin.model.Usuario;
import cl.duoc.hoteladmin.repository.UsuarioRepository;
import cl.duoc.hoteladmin.security.JwtService;

/**
 * Login, renovación de token y usuario actual.
 */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest datos) {
        // Mismo mensaje para correo o contraseña incorrectos: no revela qué correos existen
        Usuario usuario = usuarioRepository.findByCorreo(datos.correo().trim().toLowerCase())
                .orElseThrow(() -> new CredencialesInvalidasException("Correo o contraseña incorrectos"));

        if (!passwordEncoder.matches(datos.password(), usuario.getPassword())) {
            throw new CredencialesInvalidasException("Correo o contraseña incorrectos");
        }
        return crearRespuesta(usuario);
    }

    @Transactional(readOnly = true)
    public LoginResponse renovar(String correo) {
        return crearRespuesta(obtener(correo));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse usuarioActual(String correo) {
        return UsuarioResponse.desde(obtener(correo));
    }

    private Usuario obtener(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new CredencialesInvalidasException("La sesión ya no es válida"));
    }

    private LoginResponse crearRespuesta(Usuario usuario) {
        String token = jwtService.generarToken(usuario.getCorreo(), usuario.getRol().name(), usuario.getNombre());
        return new LoginResponse(token, "Bearer", jwtService.getExpiracionMs(), UsuarioResponse.desde(usuario));
    }
}
