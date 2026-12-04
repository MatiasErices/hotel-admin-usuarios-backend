package cl.duoc.hoteladmin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.duoc.hoteladmin.model.Rol;
import cl.duoc.hoteladmin.model.Usuario;

/**
 * JpaRepository ya trae el CRUD (findAll, findById, save, delete...).
 * Los métodos de abajo los genera Spring Data a partir de su nombre.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    boolean existsByRun(String run);

    long countByRol(Rol rol);
}
