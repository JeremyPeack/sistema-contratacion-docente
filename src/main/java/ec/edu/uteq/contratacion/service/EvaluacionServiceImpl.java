package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.entity.Evaluacion;
import ec.edu.uteq.contratacion.repository.EvaluacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EvaluacionServiceImpl implements EvaluacionService {

    private final EvaluacionRepository repo;

    @Override
    public Evaluacion save(Evaluacion e) {
        e.setFechaCreacion(new java.sql.Date(System.currentTimeMillis()));
        return repo.save(e);
    }
}
