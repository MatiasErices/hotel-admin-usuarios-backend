package cl.duoc.hoteladmin.dto;

import java.time.LocalDate;

import cl.duoc.hoteladmin.model.Rol;
import cl.duoc.hoteladmin.model.Usuario;

/**
 * Datos que salen hacia el frontend. No incluye la contraseña.
 */
public record UsuarioResponse(
        Long id,
        String run,
        String nombre,
        String apellidos,
        String correo,
        LocalDate fechaNacimiento,
        Rol rol,
        String region,
        String comuna,
        String direccion
) {
    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(
                u.getId(), u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(),
                u.getFechaNacimiento(), u.getRol(), u.getRegion(), u.getComuna(), u.getDireccion());
    }
}
