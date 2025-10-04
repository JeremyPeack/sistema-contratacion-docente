package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.Tribunal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TribunalRepository extends JpaRepository<Tribunal, Long> {

    /**
     * Método JPQL seguro: busca tribunales por el id de la convocatoria relacionada.
     * Funciona aunque el nombre de la propiedad en la entidad Convocatoria sea distinto.
     */
    @Query("SELECT t FROM Tribunal t WHERE t.convocatoria.idConvocatoria = :idConv")
    List<Tribunal> findByIdConvocatoria(@Param("idConv") Long idConvocatoria);

    /**
     * Alternativa derivada por nombre de propiedad (solo si tu entidad Tribunal tiene
     * la relación llamada 'convocatoria' y la entidad Convocatoria expone 'idConvocatoria').
     * Si prefieres usar esta, puedes eliminar el @Query anterior.
     */
    List<Tribunal> findByConvocatoria_IdConvocatoria(Long idConvocatoria);
}
