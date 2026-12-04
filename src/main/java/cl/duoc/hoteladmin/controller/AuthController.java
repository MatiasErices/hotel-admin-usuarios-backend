package cl.duoc.hoteladmin.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.hoteladmin.dto.LoginRequest;
import cl.duoc.hoteladmin.dto.LoginResponse;
import cl.duoc.hoteladmin.dto.UsuarioResponse;
import cl.duoc.hoteladmin.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Login con JWT, renovación de token y usuario actual")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Iniciar sesión", description = "Valida correo y contraseña y devuelve un token JWT. 401 si las credenciales son incorrectas.")
    @SecurityRequirements
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest datos) {
        return authService.login(datos);
    }

    @Operation(summary = "Renovar token", description = "Con un token válido, entrega uno nuevo con 1 hora más de duración.")
    @PostMapping("/refresh")
    public LoginResponse renovar(Authentication autenticacion) {
        return authService.renovar(autenticacion.getName());
    }

    @Operation(summary = "Usuario actual", description = "Devuelve los datos del dueño del token. Sirve para validar la sesión al recargar la página.")
    @GetMapping("/me")
    public UsuarioResponse usuarioActual(Authentication autenticacion) {
        return authService.usuarioActual(autenticacion.getName());
    }
}
