package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.TipoAccionAfirmativa;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TipoAccionAfirmativaRepo extends JpaRepository<TipoAccionAfirmativa, Long> {
    @Query("select t from TipoAccionAfirmativa t where t.activo=true order by t.codigo")
    List<TipoAccionAfirmativa> activos();
}
