package ec.edu.uteq.contratacion.controller;

import ec.edu.uteq.contratacion.entity.Usuario;
import ec.edu.uteq.contratacion.repository.RolRepository;
import ec.edu.uteq.contratacion.service.AuthService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AuthService authService;
    private final RolRepository rolRepository;

    public AdminController(AuthService authService, RolRepository rolRepository) {
        this.authService = authService;
        this.rolRepository = rolRepository;
    }

    // Dashboard
    @GetMapping
    public String adminHome(Model model) {
        model.addAttribute("totalUsuarios", authService.adminListUsers().size());
        model.addAttribute("totalRoles", rolRepository.count());
        return "admin/dashboard_admin";
    }

    // Listado
    @GetMapping("/usuarios")
    public String usuarios(Model model) {
        model.addAttribute("usuarios", authService.adminListUsers());
        return "admin/usuarios_lista";
    }

    // Formulario
    @GetMapping("/usuarios/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("rolesAplicativo", rolRepository.findAll());
        return "admin/usuario_form";
    }

    // Crear SIN contraseña —> genera clave automática y la envía por correo
    @PostMapping("/usuarios")
    public String crear(@RequestParam String username,
                        @RequestParam String email,
                        @RequestParam String rolAplicativo,
                        @RequestParam(required = false) String nombres,
                        @RequestParam(required = false) String apellidos,
                        RedirectAttributes ra) {
        try {
            Usuario u = authService.adminCrearConClaveYCorreo(
                    username, email, rolAplicativo, nombres, apellidos
            );
            ra.addFlashAttribute("msg", "Usuario creado y notificado: " + u.getUsername());
        } catch (RuntimeException ex) {
            String msg = ex.getMessage() == null ? "" : ex.getMessage().toLowerCase();
            if (msg.contains("ya existe")) {
                try {
                    authService.agregarRolSiNoTiene(username, rolAplicativo);
                    ra.addFlashAttribute("msg",
                            "El usuario ya existía. Se añadió el rol: " + rolAplicativo);
                } catch (RuntimeException rex) {
                    ra.addFlashAttribute("err", rex.getMessage());
                }
                return "redirect:/admin/usuarios";
            }
            ra.addFlashAttribute("err", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    // Detalle (opcional)
    @GetMapping("/usuarios/{id}")
    public String verUsuario(@PathVariable Long id, Model model) {
        Usuario u = authService.adminListUsers().stream()
                .filter(us -> us.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        model.addAttribute("usuario", u);
        return "admin/usuario_detalle";
    }

    // Eliminar
    @PostMapping("/usuarios/{id}/eliminar")
    public String eliminarUsuario(@PathVariable Long id, RedirectAttributes ra) {
        authService.eliminarUsuario(id);
        ra.addFlashAttribute("msg", "Usuario eliminado");
        return "redirect:/admin/usuarios";
    }
}
