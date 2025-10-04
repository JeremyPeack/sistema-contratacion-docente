package ec.edu.uteq.contratacion.controller;

import ec.edu.uteq.contratacion.dto.TribunalFormDto;
import ec.edu.uteq.contratacion.service.AdminTribunalService;
import ec.edu.uteq.contratacion.service.PostulanteContextService;
import ec.edu.uteq.contratacion.repository.ConvocatoriaRepository;
import ec.edu.uteq.contratacion.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.Optional;

@Controller
@RequestMapping("/admin/tribunal")
@RequiredArgsConstructor
public class AdminTribunalController {

    private final AdminTribunalService adminTribunalService;
    private final ConvocatoriaRepository convocatoriaRepo;
    private final UsuarioRepository usuarioRepo;
    private final PostulanteContextService ctx;

    @GetMapping("/conformacion")
    public String formConformacion(Model model) {
        model.addAttribute("titulo", "Conformación de Tribunal");

        // lista original (se deja por compatibilidad con otras vistas)
        var convocatorias = convocatoriaRepo.findAll();
        model.addAttribute("convocatorias", convocatorias);

        var usuariosList = usuarioRepo.findAll();
        model.addAttribute("usuarios", usuariosList); // compatibilidad

        model.addAttribute("tribunalForm", new TribunalFormDto());
        model.addAttribute("roles", Arrays.asList("PRESIDENTE","VOCAL_1","VOCAL_2","SECRETARIO","SUPLENTE"));
        model.addAttribute("active", "admin-tribunal-conformacion");
        model.addAttribute("ctxRole", "ADMIN");

        // --- Construir mapa de convocatorias id -> etiqueta legible ---
        Map<Long,String> convocatoriasMap = new LinkedHashMap<>();
        for (Object c : convocatorias) {
            Long id = tryGetLong(c, "getId", "getIdConvocatoria", "getId_convocatoria", "getIdConv");
            if (id == null) continue;
            String titulo = tryGetString(c, "getTitulo", "getTituloConvocatoria", "getNombre", "getNombreConvocatoria", "getDescripcion");
            String label = (titulo != null && !titulo.isBlank()) ? titulo : c.toString();
            convocatoriasMap.put(id, label);
        }
        model.addAttribute("convocatoriasMap", convocatoriasMap);

        // --- Construir mapa filtrado usuarios id -> "Nombre Apellido — ROL" ---
        Map<Long,String> usuariosMap = new LinkedHashMap<>();
        Set<String> allowed = Set.of("DECANO","RECTOR","COORDINADOR","COORDINADOR_DE_CARRERA","TRIBUNAL"); // ajusta si necesitas otros roles

        for (Object u : usuariosList) {
            Long id = tryGetLong(u, "getId", "getIdUsuario", "getIdUser");
            if (id == null) continue;

            String nombres = tryGetString(u, "getNombres", "getNombresUsuario", "getNombre");
            String apellidos = tryGetString(u, "getApellidos", "getApellido", "getApellidosUsuario");
            String rol = tryGetString(u, "getRol", "getRole", "getRoles", "getTipo", "getAuthorities");

            if (rol == null) continue;
            String rolUpper = rol.toUpperCase();
            if (!allowed.contains(rolUpper)) continue;

            String fullname = ((nombres == null) ? "" : nombres) + ((apellidos == null) ? "" : " " + apellidos);
            String label = (fullname.trim().isEmpty() ? u.toString() : fullname.trim()) + " — " + rolUpper;
            usuariosMap.put(id, label);
        }

        model.addAttribute("usuariosMap", usuariosMap);

        return "admin/tribunal_conformacion";
    }

    // ---------- helper reflection functions ----------
    private Long tryGetLong(Object obj, String... methods) {
        for (String m : methods) {
            try {
                var method = obj.getClass().getMethod(m);
                Object val = method.invoke(obj);
                if (val instanceof Number) return ((Number) val).longValue();
            } catch (Exception ignored) {}
        }
        return null;
    }

    private String tryGetString(Object obj, String... methods) {
        for (String m : methods) {
            try {
                var method = obj.getClass().getMethod(m);
                Object val = method.invoke(obj);
                if (val != null) return String.valueOf(val);
            } catch (Exception ignored) {}
        }
        return null;
    }



    @PostMapping("/guardar")
    public String guardarTribunal(@ModelAttribute TribunalFormDto tribunalForm, Authentication auth) {
        Long idUser = ctx.ensure(auth).idUsuario(); // obtiene el id del usuario conectado
        adminTribunalService.crearOActualizar(tribunalForm, idUser);

        return "redirect:/admin/tribunal/lista";
    }

    @GetMapping("/lista")
    public String lista(Model model) {
        model.addAttribute("titulo", "Tribunales");
        model.addAttribute("tribunales", adminTribunalService.listarTodos());
        model.addAttribute("active", "admin-tribunal-list"); // <-- activa Miembros/Lista en el menú
        model.addAttribute("ctxRole", "ADMIN");

        return "admin/tribunal_list";
    }

    @GetMapping("/{id}/miembros")
    public String miembros(@PathVariable Long id, Model model) {
        Optional<?> maybe = adminTribunalService.findById(id).map(t -> t); // evitamos acoplar tipo aquí
        model.addAttribute("titulo", "Miembros del Tribunal");
        model.addAttribute("tribunal", maybe.orElse(null));
        model.addAttribute("usuarios", usuarioRepo.findAll());
        model.addAttribute("roles", Arrays.asList("PRESIDENTE", "VOCAL_1", "VOCAL_2", "SECRETARIO", "SUPLENTE"));
        model.addAttribute("active", "admin-tribunal-list");
        model.addAttribute("ctxRole", "ADMIN");

        return "admin/tribunal_miembros";
    }
}
