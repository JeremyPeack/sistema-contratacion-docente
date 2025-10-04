package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.HojaDeVida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HojaDeVidaRepository extends JpaRepository<HojaDeVida, Long> {

    @Query("select h.id from HojaDeVida h where h.idPostulante = :idPostulante")
    Long idHojaByPostulante(@Param("idPostulante") Long idPostulante);
}
