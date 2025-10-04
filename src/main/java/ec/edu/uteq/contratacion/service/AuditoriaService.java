package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.entity.Auditoria;
import ec.edu.uteq.contratacion.repository.AuditoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditoriaService {
    private final AuditoriaRepository repo;

    public List<Auditoria> listarUsuarios() {
        return repo.findTop500ByOrderByFechaDesc();
    }
}

