// src/main/java/ec/edu/uteq/contratacion/repository/PublicacionRepository.java
package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.Publicacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PublicacionRepository extends JpaRepository<Publicacion, Long> {
    List<Publicacion> findByIdHoja(Long idHoja);
}

