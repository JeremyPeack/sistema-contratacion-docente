package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.dto.TribunalFormDto;
import ec.edu.uteq.contratacion.dto.TribunalMemberDto;
import ec.edu.uteq.contratacion.entity.Tribunal;
import ec.edu.uteq.contratacion.entity.TribunalMiembro;
import ec.edu.uteq.contratacion.repository.TribunalRepository;
import ec.edu.uteq.contratacion.repository.TribunalMiembroRepository;
import ec.edu.uteq.contratacion.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdminTribunalServiceImpl implements AdminTribunalService {

    private final TribunalRepository tribunalRepo;
    private final TribunalMiembroRepository miembroRepo;
    private final UsuarioRepository usuarioRepo;

    @Override
    @Transactional
    public Tribunal crearOActualizar(TribunalFormDto dto, Long usuarioCreador) {
        Tribunal t = dto.getIdTribunal() == null ? new Tribunal() : tribunalRepo.findById(dto.getIdTribunal()).orElse(new Tribunal());
        t.setNombre(dto.getNombre());
        // set convocatoria by id (assume setter exists)
        var conv = new Object(); // replace: fetch Convocatoria entity by id and set
        // t.setConvocatoria(conv);
        t.setResolucion(dto.getResolucion());
        t.setObservaciones(dto.getObservaciones());
        t.setFechaCreacion(Timestamp.valueOf(LocalDateTime.now()));
        t.setCreadoPor(usuarioRepo.findById(usuarioCreador).orElse(null));
        t = tribunalRepo.save(t);

        // borrar miembros anteriores si se actualiza (opcional)

        miembroRepo.findByTribunal_IdTribunal(t.getIdTribunal()).forEach(miembroRepo::delete);
        // crear miembros del dto
        for (TribunalMemberDto mDto : dto.getMiembros()) {
            TribunalMiembro m = new TribunalMiembro();
            m.setTribunal(t);
            m.setUsuario(usuarioRepo.findById(mDto.getIdUsuario()).orElseThrow());
            m.setRolTribunal(mDto.getRolTribunal());
            m.setActivo(mDto.getActivo() == null ? true : mDto.getActivo());
            miembroRepo.save(m);
        }
        return t;
    }

    @Override
    public List<Tribunal> listarPorConvocatoria(Long idConvocatoria) {
        return tribunalRepo.findByIdConvocatoria(idConvocatoria); // implementar repo method
    }

    @Override
    public List<Tribunal> listarTodos() {
        return tribunalRepo.findAll();
    }

    @Override
    public Optional<Tribunal> findById(Long id) {
        return tribunalRepo.findById(id);
    }
}
