package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.entity.SolicitudConvocatoria;
import ec.edu.uteq.contratacion.repository.SolicitudConvocatoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RectorDecisionService {

    private final SolicitudConvocatoriaRepository solicitudRepo;
    private final JdbcTemplate jdbc;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void decidir(Long idSolicitud, Long idUsuario, String accion, String observacion) {
        var sc = solicitudRepo.findWithLockingById(idSolicitud)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada"));

        if (!"ENVIADA".equals(sc.getEstado())) {
            throw new IllegalStateException("La solicitud ya fue procesada por otro usuario.");
        }

        // ✅ Llama a la función PostgreSQL que retorna void, usando query()
        jdbc.query(
                "SELECT public.fn_aprobar_convocatoria(?::bigint, ?::bigint, ?::varchar, ?::text)",
                (rs) -> {}, // Handler vacío porque no se espera resultado
                idSolicitud, idUsuario, accion, observacion
        );
    }
}
