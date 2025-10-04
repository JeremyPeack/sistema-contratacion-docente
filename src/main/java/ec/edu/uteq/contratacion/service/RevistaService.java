package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.entity.Revista;
import java.util.List;
import java.util.Optional;

public interface RevistaService {
    List<Revista> listAll();
    Optional<Revista> get(Long id);
    Revista save(Revista r);
    void delete(Long id);
}
