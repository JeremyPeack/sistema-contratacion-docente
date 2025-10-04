package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.Revista;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RevistaRepository extends JpaRepository<Revista, Long> {
    Optional<Revista> findByIssn(String issn);
}
