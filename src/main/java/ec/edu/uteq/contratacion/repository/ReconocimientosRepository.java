package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.Reconocimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReconocimientosRepository extends JpaRepository<Reconocimiento, Long> {
    List<Reconocimiento> findByIdHojaAndActivoTrue(Long idHoja);
}
