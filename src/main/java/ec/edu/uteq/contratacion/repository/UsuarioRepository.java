package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);

    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByEmailIgnoreCase(String email);
    Optional<Usuario> findByUsernameIgnoreCase(String username);
    Optional<Usuario> findByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email);
    boolean existsByPostgresUsernameIgnoreCase(String postgresUsername);

    // === NUEVO: devuelve el id del usuario por username ===
    default Long idByUsername(String username) {
        return findByUsername(username).map(Usuario::getId).orElse(null);
    }

    // Si prefieres forzar SQL nativo, descomenta y ajusta el nombre de la tabla:
    // @Query(value = "select id_usuario from usuario where username = :u", nativeQuery = true)
    // Long idByUsername(@Param("u") String username);
}
