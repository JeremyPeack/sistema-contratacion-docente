package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.SolicitudConvocatoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface SolicitudConvocatoriaRepository extends JpaRepository<SolicitudConvocatoria, Long> {

    @Query("select s from SolicitudConvocatoria s " +
            "where s.idUsuario = :idUsuario " +
            "order by s.fechaSolicitud desc, s.id desc")
    List<SolicitudConvocatoria> listarDelUsuario(@Param("idUsuario") Long idUsuario);

    List<SolicitudConvocatoria> findByEstado(String estado);

    @Query("""
           select count(s) from SolicitudConvocatoria s where s.estado = 'ENVIADA'
           """)
    long countEnviadas();

    @Query("""
           select count(s) from SolicitudConvocatoria s where s.estado = 'PUBLICADA'
           """)
    long countAprobadas();

    @Query("""
           select count(s) from SolicitudConvocatoria s where s.estado = 'RECHAZADA'
           """)
    long countRechazadas();

    @Query("""
           select count(s) from SolicitudConvocatoria s where s.estado = 'MODIFICACION_REQUERIDA'
           """)
    long countModificaciones();

    // 🔒 Método con bloqueo pesimista: garantiza que solo un rector procese la solicitud a la vez
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SolicitudConvocatoria> findWithLockingById(Long id);
}
