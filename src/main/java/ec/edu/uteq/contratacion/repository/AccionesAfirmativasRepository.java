package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.AccionesAfirmativas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AccionesAfirmativasRepository extends JpaRepository<AccionesAfirmativas, Long> {

    // Trae la última fila por id_postulante usando el PK
    @Query(value = """
        SELECT *
        FROM acciones_afirmativas
        WHERE id_postulante = :idPostulante
        ORDER BY id_accion_afirmativa DESC
        LIMIT 1
        """, nativeQuery = true)
    Optional<AccionesAfirmativas> findLastByIdPostulante(@Param("idPostulante") Long idPostulante);
}
