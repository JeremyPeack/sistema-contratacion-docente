package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.Postulante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PostulanteRepository extends JpaRepository<Postulante, Long> {

    @Query("select p.id from Postulante p where p.idPersona = :idPersona")
    Long idPostulanteByPersona(@Param("idPersona") Long idPersona);
    // PostulanteRepository.java


}
