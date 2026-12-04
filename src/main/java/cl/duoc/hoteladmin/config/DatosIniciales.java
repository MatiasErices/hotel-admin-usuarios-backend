package cl.duoc.hoteladmin.config;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import cl.duoc.hoteladmin.model.Rol;
import cl.duoc.hoteladmin.model.Usuario;
import cl.duoc.hoteladmin.repository.UsuarioRepository;

/**
 * Si la tabla usuario está vacía (base recién creada), crea un usuario por rol
 * para poder iniciar sesión la primera vez. Si ya hay usuarios, no hace nada.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }
        usuarioRepository.save(crear("11111111-1", "Administrador", "Principal", "admin@hotelgransantiago.cl",
                "Admin2026", LocalDate.of(1990, 1, 15), Rol.ADMIN, "Región Metropolitana", "Santiago",
                "Av. Libertador Bernardo O'Higgins 1234"));
        usuarioRepository.save(crear("22222222-2", "Valentina", "Rojas Soto", "vendedor@hotelgransantiago.cl",
                "Vende2026", LocalDate.of(1998, 7, 20), Rol.VENDEDOR, "Región Metropolitana", "Providencia",
                "Av. Providencia 2020"));
        usuarioRepository.save(crear("33333333-3", "Camila", "Muñoz Díaz", "cliente@correo.cl",
                "Cliente2026", LocalDate.of(2000, 3, 5), Rol.CLIENTE, "Región de Valparaíso", "Viña del Mar",
                "Calle Valparaíso 555"));
        log.info("Datos iniciales creados: admin, vendedor y cliente de prueba");
    }

    private Usuario crear(String run, String nombre, String apellidos, String correo, String password,
            LocalDate fechaNacimiento, Rol rol, String region, String comuna, String direccion) {
        Usuario u = new Usuario();
        u.setRun(run);
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setCorreo(correo);
        u.setPassword(passwordEncoder.encode(password));
        u.setFechaNacimiento(fechaNacimiento);
        u.setRol(rol);
        u.setRegion(region);
        u.setComuna(comuna);
        u.setDireccion(direccion);
        return u;
    }
}
