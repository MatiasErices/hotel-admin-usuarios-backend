package cl.duoc.hoteladmin.dto;

import java.time.LocalDate;

import cl.duoc.hoteladmin.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que llegan desde el frontend para crear o editar un usuario.
 * Las reglas son las mismas que tenía admin-usuario-form.js en el sitio original.
 * La contraseña es opcional al editar (si viene null se mantiene la anterior).
 */
public record UsuarioRequest(

        @NotBlank(message = "El RUN es obligatorio")
        @Pattern(regexp = "^[0-9]{7,8}-[0-9kK]$", message = "RUN inválido. Formato: 12345678-9")
        String run,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede superar 50 caracteres")
        String nombre,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Los apellidos no pueden superar 100 caracteres")
        String apellidos,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        @Size(max = 100, message = "El correo no puede superar 100 caracteres")
        String correo,

        @Size(min = 6, max = 50, message = "La contraseña debe tener entre 6 y 50 caracteres")
        String password,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        LocalDate fechaNacimiento,

        @NotNull(message = "El rol es obligatorio")
        Rol rol,

        @NotBlank(message = "La región es obligatoria")
        @Size(max = 60, message = "La región no puede superar 60 caracteres")
        String region,

        @NotBlank(message = "La comuna es obligatoria")
        @Size(max = 60, message = "La comuna no puede superar 60 caracteres")
        String comuna,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 150, message = "La dirección no puede superar 150 caracteres")
        String direccion
) {
}
