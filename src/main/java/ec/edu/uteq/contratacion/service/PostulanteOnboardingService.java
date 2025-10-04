package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.entity.Persona;
import ec.edu.uteq.contratacion.entity.Usuario;
import ec.edu.uteq.contratacion.repository.PersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostulanteOnboardingService {

    private final PersonaRepository personaRepo;

    // Verifica si el usuario debe completar sus datos en Persona
    public boolean requiereCompletarPersona(Long idUsuario) {
        return !personaRepo.existsByUsuarioId(idUsuario);
    }

    // Guardar datos iniciales de Persona para un usuario
    @Transactional
    public Persona guardarPersonaInicial(Long idUsuario, Persona p) {
        p.setId(null);
        Usuario u = new Usuario();
        u.setId(idUsuario);
        p.setUsuario(u);
        return personaRepo.save(p);
    }
}
