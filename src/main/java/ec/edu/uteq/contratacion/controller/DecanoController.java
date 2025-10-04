package ec.edu.uteq.contratacion.controller;

import ec.edu.uteq.contratacion.entity.SolicitudConvocatoria;
import ec.edu.uteq.contratacion.repository.SolicitudConvocatoriaRepository;
import ec.edu.uteq.contratacion.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/decano")
public class DecanoController {

    private static final Set<String> VALID_TIPOS = Set.of("MT","TC","TP");

    private final SolicitudConvocatoriaRepository repo;
    private final UsuarioRepository uRepo;

    public DecanoController(SolicitudConvocatoriaRepository repo, UsuarioRepository uRepo) {
        this.repo = repo;
        this.uRepo = uRepo;
    }

    // <-- NECESARIO para que el menú solo muestre Decano
    @ModelAttribute
    public void comunes(Model model) {
        model.addAttribute("ctxRole", "DECANO");
    }

    @GetMapping
    public String dashboard(Model model){
        model.addAttribute("active","dec-inicio");
        model.addAttribute("titulo","Panel del Decano");
        return "decano/dashboard";
    }

    @GetMapping("/convocatorias")
    public String lista(Authentication auth, Model model){
        Long idUsuario = uRepo.idByUsername(auth.getName());
        List<SolicitudConvocatoria> items = repo.listarDelUsuario(idUsuario);
        model.addAttribute("items", items);
        model.addAttribute("active","dec-conv");
        model.addAttribute("titulo","Solicitudes de convocatoria");
        return "decano/convocatorias_lista";
    }

    @GetMapping({"/convocatorias/nueva","/convocatorias/editar/{id}"})
    public String form(@PathVariable(required = false) Long id, Model model){
        SolicitudConvocatoria sc = (id==null)
                ? new SolicitudConvocatoria()
                : repo.findById(id).orElse(new SolicitudConvocatoria());

        model.addAttribute("sc", sc);
        model.addAttribute("tiposDedicacion", VALID_TIPOS);
        model.addAttribute("active","dec-conv");
        model.addAttribute("titulo", (id==null?"Nueva":"Editar")+" solicitud");
        return "decano/convocatorias_form";
    }

    @PostMapping("/convocatorias/guardar")
    public String guardar(@ModelAttribute("sc") SolicitudConvocatoria sc,
                          @RequestParam(defaultValue = "BORRADOR") String accion,
                          Authentication auth,
                          RedirectAttributes ra){

        Long idUsuario = uRepo.idByUsername(auth.getName());
        sc.setIdUsuario(idUsuario);

        if (sc.getFechaSolicitud() == null) sc.setFechaSolicitud(LocalDate.now());

        if (sc.getTipoDedicacion() != null) {
            sc.setTipoDedicacion(sc.getTipoDedicacion().toUpperCase());
            if (!VALID_TIPOS.contains(sc.getTipoDedicacion())) {
                ra.addFlashAttribute("error","Tipo de dedicación inválido (MT/TC/TP).");
                return "redirect:/decano/convocatorias";
            }
        }

        if (sc.getFechaInicioPropuesta()!=null && sc.getFechaSolicitud()!=null
                && sc.getFechaInicioPropuesta().isBefore(sc.getFechaSolicitud())) {
            ra.addFlashAttribute("error","La fecha de inicio propuesta no puede ser anterior a la fecha de solicitud.");
            return "redirect:/decano/convocatorias";
        }

        sc.setEstado("ENVIAR".equalsIgnoreCase(accion) ? "ENVIADA" : "BORRADOR");
        repo.save(sc);

        ra.addFlashAttribute("ok", "Solicitud guardada correctamente.");
        return "redirect:/decano/convocatorias";
    }

    @PostMapping("/convocatorias/{id}/enviar")
    public String enviar(@PathVariable Long id, RedirectAttributes ra){
        repo.findById(id).ifPresent(sc -> {
            sc.setEstado("ENVIADA");
            repo.save(sc);
        });
        ra.addFlashAttribute("ok","Solicitud enviada.");
        return "redirect:/decano/convocatorias";
    }

    @PostMapping("/convocatorias/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra){
        repo.deleteById(id);
        ra.addFlashAttribute("ok","Solicitud eliminada.");
        return "redirect:/decano/convocatorias";
    }
}
