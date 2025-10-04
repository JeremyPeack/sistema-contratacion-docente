package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.dto.TribunalFormDto;
import ec.edu.uteq.contratacion.entity.Tribunal;
import java.util.List;
import java.util.Optional;

public interface AdminTribunalService {
    Tribunal crearOActualizar(TribunalFormDto dto, Long usuarioCreador);
    List<Tribunal> listarPorConvocatoria(Long idConvocatoria);
    List<Tribunal> listarTodos();
    Optional<Tribunal> findById(Long id);
}
