package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.entity.Persona;
import ec.edu.uteq.contratacion.entity.Usuario;
import ec.edu.uteq.contratacion.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PersonaSetupService {

    private final PersonaRepository personaRepo;

    public boolean faltaPersona(Long usuarioId){
        return !personaRepo.existsByUsuarioId(usuarioId);
    }

    @Transactional
    public Persona guardarInicial(Long usuarioId, Persona p){
        p.setId(null);
        Usuario u = new Usuario();
        u.setId(usuarioId);
        p.setUsuario(u);
        return personaRepo.save(p);
    }
}
