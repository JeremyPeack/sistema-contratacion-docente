package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.HojaDeVida;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface HojaVidaRepository extends Repository<HojaDeVida, Long> {

    @Query(value = "select id_hoja from hoja_de_vida where id_postulante=:post", nativeQuery = true)
    Long idHojaByPostulante(@Param("post") Long idPostulante);

    @Modifying @Transactional
    @Query(value = "insert into hoja_de_vida(id_postulante) values(:post) returning id_hoja", nativeQuery = true)
    Long crearHoja(@Param("post") Long idPostulante);
}
