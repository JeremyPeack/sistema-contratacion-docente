package ec.edu.uteq.contratacion.service;

import ec.edu.uteq.contratacion.entity.HojaDeVida;
import ec.edu.uteq.contratacion.entity.Persona;
import ec.edu.uteq.contratacion.entity.Postulante;
import ec.edu.uteq.contratacion.entity.Usuario;
import ec.edu.uteq.contratacion.repository.HojaDeVidaRepository;
import ec.edu.uteq.contratacion.repository.PersonaRepository;
import ec.edu.uteq.contratacion.repository.PostulanteRepository;
import ec.edu.uteq.contratacion.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostulanteContextService {

    private final UsuarioRepository uRepo;
    private final PersonaRepository pRepo;
    private final PostulanteRepository postRepo;
    private final HojaDeVidaRepository hojaRepo;
    private final JdbcTemplate jdbc;   // ✅ para usar funciones SQL (fn_perfil_completo)

    private final TribunalService tribunalService;

    /** Contexto que usas en el con  public record Ctx(Usuario user, Long idHoja, ...) {}

     public Ctx ensure(Authentication auth) {trolador (c.idHoja()) */
    public record Ctx(Long idUsuario, Long idPersona, Long idPostulante, Long idHoja){}

    /** Garantiza que existan: Persona -> Postulante -> HojaDeVida */
    @Transactional
    public Ctx ensure(Authentication auth){
        if (auth == null || auth.getName() == null) {
            throw new IllegalStateException("Sesión no válida.");
        }

        // === 1) usuario ===
        var usuario = uRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado: " + auth.getName()));
        Long idUsuario = usuario.getId();

        // === 2) persona (crea mínima si no existe) ===
        Long idPersona = pRepo.idPersonaByUsuario(idUsuario);
        if (idPersona == null) {
            var p = new Persona();
            var u = new Usuario(); u.setId(idUsuario);
            p.setUsuario(u);

            // Campos mínimos para no violar NOT NULL de tu tabla
            p.setCedula("PENDIENTE");
            p.setNombre("");
            p.setApellido("");

            idPersona = pRepo.save(p).getId();
        }

        // === 3) postulante (FK a persona) ===
        Long idPostulante = postRepo.idPostulanteByPersona(idPersona);
        if (idPostulante == null) {
            var post = new Postulante();
            post.setIdPersona(idPersona);   // ✅ aquí se usa setIdPersona, no setPersona
            post.setEstado("ACTIVO");
            idPostulante = postRepo.save(post).getId();
        }

        // === 4) hoja_de_vida (FK a postulante) ===
        Long idHoja = hojaRepo.idHojaByPostulante(idPostulante);
        if (idHoja == null) {
            var h = new HojaDeVida();
            h.setIdPostulante(idPostulante);   // ✅ igual, usa setIdPostulante
            idHoja = hojaRepo.save(h).getId();
        }

        return new Ctx(idUsuario, idPersona, idPostulante, idHoja);
    }

    /** Verifica el % de completitud del perfil usando fn_perfil_completo */
    public int porcentajePerfil(Long idUsuario){
        Integer result = jdbc.queryForObject(
                "SELECT fn_perfil_completo(?)",
                Integer.class,
                idUsuario
        );
        return result != null ? result : 0;
    }
}
