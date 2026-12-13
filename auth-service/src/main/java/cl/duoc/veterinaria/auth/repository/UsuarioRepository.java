package cl.duoc.veterinaria.auth.repository;

import cl.duoc.veterinaria.auth.model.Rol;
import cl.duoc.veterinaria.auth.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    long countByActivoTrueAndRol(Rol rol);
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
}
