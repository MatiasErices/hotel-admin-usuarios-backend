package cl.duoc.hoteladmin.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import cl.duoc.hoteladmin.dto.UsuarioRequest;
import cl.duoc.hoteladmin.dto.UsuarioResponse;
import cl.duoc.hoteladmin.exception.RecursoNoEncontradoException;
import cl.duoc.hoteladmin.exception.ReglaNegocioException;
import cl.duoc.hoteladmin.model.Rol;
import cl.duoc.hoteladmin.model.Usuario;
import cl.duoc.hoteladmin.repository.UsuarioRepository;

/**
 * Pruebas unitarias de la lógica de negocio de usuarios.
 * Se usa Mockito para simular el repositorio (no se necesita MySQL).
 */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private UsuarioRequest request(String run, String correo, String password, Rol rol) {
        return new UsuarioRequest(run, "Juan", "Pérez Soto", correo, password,
                LocalDate.of(1995, 5, 10), rol, "Región Metropolitana", "Santiago", "Calle 123");
    }

    private Usuario usuarioExistente(Long id, Rol rol) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setRun("11111111-1");
        u.setNombre("Admin");
        u.setApellidos("Principal");
        u.setCorreo("admin@hotel.cl");
        u.setPassword("HASH_ANTIGUO");
        u.setRol(rol);
        return u;
    }

    @Test
    void crear_guardaUsuarioConPasswordEncriptadaYDatosNormalizados() {
        when(usuarioRepository.existsByRun("12345678-K")).thenReturn(false);
        when(usuarioRepository.existsByCorreo("juan@hotel.cl")).thenReturn(false);
        when(passwordEncoder.encode("secreto123")).thenReturn("HASH_BCRYPT");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        UsuarioResponse resultado = usuarioService.crear(
                request(" 12345678-k ", "  Juan@Hotel.CL ", "secreto123", Rol.VENDEDOR));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertEquals("HASH_BCRYPT", captor.getValue().getPassword());
        assertEquals(10L, resultado.id());
        assertEquals("12345678-K", resultado.run());
        assertEquals("juan@hotel.cl", resultado.correo());
        assertEquals(Rol.VENDEDOR, resultado.rol());
    }

    @Test
    void crear_conRunRepetido_lanzaReglaNegocio() {
        when(usuarioRepository.existsByRun("12345678-9")).thenReturn(true);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> usuarioService.crear(request("12345678-9", "otro@hotel.cl", "secreto123", Rol.CLIENTE)));

        assertEquals("Ya existe un usuario con el RUN 12345678-9", ex.getMessage());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void crear_conCorreoRepetido_lanzaReglaNegocio() {
        when(usuarioRepository.existsByRun("12345678-9")).thenReturn(false);
        when(usuarioRepository.existsByCorreo("juan@hotel.cl")).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> usuarioService.crear(request("12345678-9", "juan@hotel.cl", "secreto123", Rol.CLIENTE)));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void crear_sinPassword_lanzaReglaNegocio() {
        assertThrows(ReglaNegocioException.class,
                () -> usuarioService.crear(request("12345678-9", "juan@hotel.cl", null, Rol.CLIENTE)));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void buscarPorId_inexistente_lanzaRecursoNoEncontrado() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> usuarioService.buscarPorId(99L));
        assertEquals("No existe un usuario con id 99", ex.getMessage());
    }

    @Test
    void actualizar_sinPassword_mantieneLaContraseñaAnterior() {
        Usuario existente = usuarioExistente(1L, Rol.VENDEDOR);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        usuarioService.actualizar(1L, request("11111111-1", "admin@hotel.cl", null, Rol.VENDEDOR));

        assertEquals("HASH_ANTIGUO", existente.getPassword());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void actualizar_quitarRolAlUnicoAdmin_lanzaReglaNegocio() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioExistente(1L, Rol.ADMIN)));
        when(usuarioRepository.countByRol(Rol.ADMIN)).thenReturn(1L);

        assertThrows(ReglaNegocioException.class,
                () -> usuarioService.actualizar(1L, request("11111111-1", "admin@hotel.cl", null, Rol.CLIENTE)));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void eliminar_unicoAdmin_lanzaReglaNegocio() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuarioExistente(1L, Rol.ADMIN)));
        when(usuarioRepository.countByRol(Rol.ADMIN)).thenReturn(1L);

        assertThrows(ReglaNegocioException.class, () -> usuarioService.eliminar(1L));
        verify(usuarioRepository, never()).delete(any());
    }

    @Test
    void eliminar_usuarioNormal_loElimina() {
        Usuario vendedor = usuarioExistente(2L, Rol.VENDEDOR);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(vendedor));

        usuarioService.eliminar(2L);

        verify(usuarioRepository).delete(vendedor);
    }
}
