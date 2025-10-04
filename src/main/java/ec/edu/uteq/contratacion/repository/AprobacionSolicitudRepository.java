package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.AprobacionSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AprobacionSolicitudRepository extends JpaRepository<AprobacionSolicitud, Long> {

    List<AprobacionSolicitud> findByIdSolicitudOrderByFechaAprobacionDesc(Long idSolicitud);

    @Query("""
           select a from AprobacionSolicitud a
           where a.idUsuario = :idUsuario
           order by a.fechaAprobacion desc
           """)
    List<AprobacionSolicitud> historialDelRector(Long idUsuario);
}
