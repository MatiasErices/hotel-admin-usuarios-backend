package cl.duoc.hoteladmin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.duoc.hoteladmin.model.Usuario;
import cl.duoc.hoteladmin.model.Rol;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    boolean existsByRun(String run);

    long countByRol(Rol rol);
}