package ec.edu.uteq.contratacion.controller;

import ec.edu.uteq.contratacion.entity.Revista;
import ec.edu.uteq.contratacion.service.RevistaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin/revistas")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','ADMINISTRADOR')")
@Slf4j
public class AdminRevistaController {

    private final RevistaService service;

    // Atributos comunes para el layout/sidebar
    @ModelAttribute
    public void common(Model model) {
        model.addAttribute("active", "admin-revistas");
        model.addAttribute("titulo", "Revistas");
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("revistas", service.listAll());
        return "admin/list";              // templates/admin/list.html
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("revista", new Revista());
        return "admin/form";              // templates/admin/form.html
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Optional<Revista> r = service.get(id);
        if (r.isEmpty()) {
            ra.addFlashAttribute("error", "Revista no encontrada");
            return "redirect:/admin/revistas";
        }
        model.addAttribute("revista", r.get());
        return "admin/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("revista") Revista revista,
                          BindingResult br,
                          RedirectAttributes ra,
                          Model model) {
        if (br.hasErrors()) {
            return "admin/form"; // muestra errores con #fields
        }
        try {
            service.save(revista);
            ra.addFlashAttribute("success", "Guardado correctamente");
            return "redirect:/admin/revistas";
        } catch (Exception e) {
            log.error("Error guardando revista", e);
            model.addAttribute("error", "Error al guardar: " + e.getMessage());
            return "admin/form";
        }
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        Optional<Revista> r = service.get(id);
        if (r.isEmpty()) {
            ra.addFlashAttribute("error", "Revista no encontrada");
            return "redirect:/admin/revistas";
        }
        try {
            service.delete(id);
            ra.addFlashAttribute("success", "Eliminado");
        } catch (Exception e) {
            log.error("Error eliminando revista id={}", id, e);
            ra.addFlashAttribute("error", "Error al eliminar: " + e.getMessage());
        }
        return "redirect:/admin/revistas";
    }
}
