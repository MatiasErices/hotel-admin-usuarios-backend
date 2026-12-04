package cl.duoc.hoteladmin.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.duoc.hoteladmin.dto.UsuarioRequest;
import cl.duoc.hoteladmin.dto.UsuarioResponse;
import cl.duoc.hoteladmin.exception.RecursoNoEncontradoException;
import cl.duoc.hoteladmin.exception.ReglaNegocioException;
import cl.duoc.hoteladmin.model.Rol;
import cl.duoc.hoteladmin.model.Usuario;
import cl.duoc.hoteladmin.repository.UsuarioRepository;

/**
 * Lógica de negocio de usuarios:
 *  - RUN y correo únicos (correo en minúsculas, RUN con K mayúscula).
 *  - Contraseña obligatoria al crear, opcional al editar, siempre encriptada con BCrypt.
 *  - No se puede eliminar ni quitar el rol al único administrador.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return UsuarioResponse.desde(obtener(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest datos) {
        if (datos.password() == null || datos.password().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria al crear un usuario");
        }
        String run = normalizarRun(datos.run());
        String correo = normalizarCorreo(datos.correo());

        if (usuarioRepository.existsByRun(run)) {
            throw new ReglaNegocioException("Ya existe un usuario con el RUN " + run);
        }
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ReglaNegocioException("Ya existe un usuario con el correo " + correo);
        }

        Usuario usuario = new Usuario();
        copiarDatos(datos, usuario, run, correo);
        usuario.setPassword(passwordEncoder.encode(datos.password()));
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest datos) {
        Usuario usuario = obtener(id);
        String run = normalizarRun(datos.run());
        String correo = normalizarCorreo(datos.correo());

        if (!run.equals(usuario.getRun()) && usuarioRepository.existsByRun(run)) {
            throw new ReglaNegocioException("Ya existe un usuario con el RUN " + run);
        }
        if (!correo.equals(usuario.getCorreo()) && usuarioRepository.existsByCorreo(correo)) {
            throw new ReglaNegocioException("Ya existe un usuario con el correo " + correo);
        }
        if (usuario.getRol() == Rol.ADMIN && datos.rol() != Rol.ADMIN
                && usuarioRepository.countByRol(Rol.ADMIN) <= 1) {
            throw new ReglaNegocioException("No se puede quitar el rol al único administrador del sistema");
        }

        copiarDatos(datos, usuario, run, correo);
        if (datos.password() != null && !datos.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(datos.password()));
        }
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = obtener(id);
        if (usuario.getRol() == Rol.ADMIN && usuarioRepository.countByRol(Rol.ADMIN) <= 1) {
            throw new ReglaNegocioException("No se puede eliminar al único administrador del sistema");
        }
        usuarioRepository.delete(usuario);
    }

    private Usuario obtener(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un usuario con id " + id));
    }

    private String normalizarRun(String run) {
        return run.trim().toUpperCase();
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase();
    }

    private void copiarDatos(UsuarioRequest datos, Usuario usuario, String run, String correo) {
        usuario.setRun(run);
        usuario.setCorreo(correo);
        usuario.setNombre(datos.nombre().trim());
        usuario.setApellidos(datos.apellidos().trim());
        usuario.setFechaNacimiento(datos.fechaNacimiento());
        usuario.setRol(datos.rol());
        usuario.setRegion(datos.region().trim());
        usuario.setComuna(datos.comuna().trim());
        usuario.setDireccion(datos.direccion().trim());
    }
}
