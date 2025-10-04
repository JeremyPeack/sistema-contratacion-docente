// src/main/java/ec/edu/uteq/contratacion/repository/TribunalMiembroRepository.java
package ec.edu.uteq.contratacion.repository;

import ec.edu.uteq.contratacion.entity.TribunalMiembro;
import ec.edu.uteq.contratacion.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TribunalMiembroRepository extends JpaRepository<TribunalMiembro, Long> {

    // devuelve todos los miembros de un tribunal por id_tribunal
    List<TribunalMiembro> findByTribunal_IdTribunal(Long idTribunal);

    // devuelve todos los miembros asignados a un usuario (usa en el panel tribunal)
    List<TribunalMiembro> findByUsuario(Usuario usuario);

    // alternativa por id de usuario (si prefieres pasar ids)
    List<TribunalMiembro> findByUsuario_Id(Long idUsuario);
}
