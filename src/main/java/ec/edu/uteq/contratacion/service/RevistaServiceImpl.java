package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.entity.Revista;
import ec.edu.uteq.contratacion.repository.RevistaRepository;
import ec.edu.uteq.contratacion.service.RevistaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RevistaServiceImpl implements RevistaService {

    private final RevistaRepository repo;

    @Override
    public List<Revista> listAll() {
        return repo.findAll();
    }

    @Override
    public Optional<Revista> get(Long id) {
        return repo.findById(id);
    }

    @Override
    public Revista save(Revista r) {
        if (r.getFechaCreacion() == null) r.setFechaCreacion(LocalDateTime.now());
        return repo.save(r);
    }

    @Override
    public void delete(Long id) {
        repo.deleteById(id);
    }
}
