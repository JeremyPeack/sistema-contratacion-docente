package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.FormacionAcademica;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FormacionAcademicaRepository extends JpaRepository<FormacionAcademica, Long> {

    // Usa nombres de PROPIEDADES de la entidad (camelCase)
    List<FormacionAcademica> findByIdHojaOrderByFechaInicioDesc(Long idHoja);
}
