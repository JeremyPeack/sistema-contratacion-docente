package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Long> {

    boolean existsByUsuarioId(Long usuarioId);

    Persona findByUsuarioId(Long usuarioId);

    @Query("select p.id from Persona p where p.usuario.id = :idUsuario")
    Long idPersonaByUsuario(@Param("idUsuario") Long idUsuario);

}
