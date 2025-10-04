package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.entity.Tribunal;
import ec.edu.uteq.contratacion.entity.TribunalMiembro;
import ec.edu.uteq.contratacion.entity.Usuario;
import ec.edu.uteq.contratacion.repository.TribunalMiembroRepository;
import ec.edu.uteq.contratacion.repository.TribunalRepository;
import ec.edu.uteq.contratacion.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TribunalServiceImpl implements TribunalService {

    private final TribunalRepository tribunalRepo;
    private final TribunalMiembroRepository miembroRepo;
    private final UsuarioRepository usuarioRepo;

    @Override
    public Tribunal crearTribunal(Tribunal tribunal, List<Long> idUsuarios, List<String> roles) {
        tribunal.setFechaCreacion(Timestamp.valueOf(LocalDateTime.now()));
        Tribunal guardado = tribunalRepo.save(tribunal);

        for (int i = 0; i < idUsuarios.size(); i++) {
            TribunalMiembro m = new TribunalMiembro();
            m.setTribunal(guardado);
            m.setUsuario(usuarioRepo.findById(idUsuarios.get(i)).orElseThrow());
            m.setRolTribunal(roles.get(i));
            m.setActivo(true);
            m.setFechaAsignacion(Timestamp.valueOf(LocalDateTime.now()));
            miembroRepo.save(m);
        }

        return guardado;
    }

    @Override
    public List<Tribunal> listarTribunales() {
        return tribunalRepo.findAll();
    }

    @Override
    public List<TribunalMiembro> obtenerTribunalesDelUsuario(Usuario usuario) {
        return miembroRepo.findByUsuario(usuario);
    }
}
