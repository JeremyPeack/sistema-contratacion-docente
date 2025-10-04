package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;



public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
    List<Auditoria> findTop500ByOrderByFechaDesc(); // usa el campo "fecha"
}
