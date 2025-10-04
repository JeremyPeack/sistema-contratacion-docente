package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.Postulacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface PostulacionRepository extends JpaRepository<Postulacion, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(value = """
        INSERT INTO public.postulaciones(id_postulante, id_convocatoria, fecha_postulacion, estado)
        VALUES (:post, :conv, NOW(), 'REGISTRADA')
        ON CONFLICT (id_postulante, id_convocatoria) DO NOTHING
        """, nativeQuery = true)
    int postular(@Param("conv") Long idConvocatoria, @Param("post") Long idPostulante);

    boolean existsByIdPostulanteAndIdConvocatoria(Long idPostulante, Long idConvocatoria);
}
