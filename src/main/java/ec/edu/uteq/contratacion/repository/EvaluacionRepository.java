package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.Evaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EvaluacionRepository extends JpaRepository<Evaluacion, Long> {
    List<Evaluacion> findByIdTribunal(Long idTribunal);
    List<Evaluacion> findByIdPostulacion(Long idPostulacion);
}
