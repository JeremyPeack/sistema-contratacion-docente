package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.Convocatoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

public interface ConvocatoriaRepository extends JpaRepository<Convocatoria, Long> {

    // Postulante: activas vigentes
    @Query(value = """
      select * from convocatorias
      where coalesce(estado,'') not in ('BORRADOR','CERRADA')
        and (fecha_apertura is null or current_date>=fecha_apertura)
        and (fecha_cierre   is null or current_date<=fecha_cierre)
      order by fecha_creacion desc
      """, nativeQuery = true)
    List<Convocatoria> activas();

    // Dashboard: conteo por estado
    @Query(value = "select coalesce(estado,'BORRADOR') estado, count(*) cnt from convocatorias group by 1 order by 1", nativeQuery = true)
    List<Object[]> resumenPorEstado();

    // Decano: listado con filtro
    @Query(value = """
      select * from convocatorias
      where coalesce(estado,'BORRADOR') in ('BORRADOR','ENVIADA','OBSERVADA','APROBADA','PUBLICADA','CERRADA')
        and (:estado is null or :estado='' or coalesce(estado,'BORRADOR') = :estado)
      order by fecha_creacion desc nulls last, id_convocatoria desc
      """, nativeQuery = true)
    List<Convocatoria> listarParaDecano(@Param("estado") String estado);

    // Cambiar estado
    @Transactional @Modifying
    @Query(value = "update convocatorias set estado=:estado where id_convocatoria=:id", nativeQuery = true)
    void cambiarEstado(@Param("id") Long id, @Param("estado") String estado);
    // Convocatorias activas desde la vista
    @Query(value = """
        SELECT id_convocatoria, titulo, descripcion, fecha_inicio, fecha_fin
        FROM v_convocatorias_publicadas
        """, nativeQuery = true)
    List<Object[]> convocatoriasPublicadas();
}
