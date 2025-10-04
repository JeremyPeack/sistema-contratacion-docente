package ec.edu.uteq.contratacion.controller;

import ec.edu.uteq.contratacion.entity.Evaluacion;
import ec.edu.uteq.contratacion.entity.TribunalMiembro;
import ec.edu.uteq.contratacion.entity.Usuario;
import ec.edu.uteq.contratacion.repository.PostulanteRepository;
import ec.edu.uteq.contratacion.repository.UsuarioRepository;
import ec.edu.uteq.contratacion.service.EvaluacionService;
import ec.edu.uteq.contratacion.service.PostulanteContextService;
import ec.edu.uteq.contratacion.service.TribunalService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Controller
@RequestMapping("/tribunal")
@RequiredArgsConstructor
public class TribunalController {

    private final PostulanteContextService ctx;
    private final TribunalService tribunalService;
    private final UsuarioRepository usuarioRepo;

    private final PostulanteRepository postulanteRepo;        // si usas postulantes
    private final EvaluacionService evaluacionService;

    @GetMapping
    public String dashboard(Model m){
        m.addAttribute("titulo", "Panel del Tribunal");
        return "tribunal/dashboard_tribunal";
    }

    @GetMapping("/reportes")
    public String reportes(Model m){
        m.addAttribute("titulo", "Reportes");
        return "tribunal/reportes";
    }

    @GetMapping("/evaluaciones")
    public String evaluaciones(Model m, Authentication auth) {
        Long idUsuario = ctx.ensure(auth).idUsuario(); // ✅ Obtenemos el ID del usuario
        Usuario actual = usuarioRepo.findById(idUsuario).orElseThrow(); // ✅ Buscamos el Usuario
        List<TribunalMiembro> tribunales = tribunalService.obtenerTribunalesDelUsuario(actual);

        m.addAttribute("titulo", "Mis evaluaciones");
        m.addAttribute("tribunales", tribunales);
        return "tribunal/evaluaciones_lista";
    }

    @GetMapping("/evaluar/{id}")
    public String evaluarTribunal(@PathVariable Long id, Model model) {
        model.addAttribute("titulo", "Evaluación de Postulantes");
        model.addAttribute("idTribunal", id);
        return "tribunal/evaluar_postulantes";
    }

    @PostMapping("/guardar-evaluacion")
    public String guardarEvaluacion(
            @RequestParam Long idTribunal,
            @RequestParam Long idPostulacion,
            @RequestParam String tipoEvaluacion,
            @RequestParam(required=false) Integer puntaje,
            @RequestParam(required=false) String observaciones,
            @RequestParam(required=false) MultipartFile evidencia,
            Authentication auth
    ) throws Exception {
        Evaluacion e = new Evaluacion();
        e.setIdTribunal(idTribunal);
        e.setIdPostulacion(idPostulacion);
        e.setTipoEvaluacion(tipoEvaluacion);
        e.setPuntaje(puntaje);
        e.setObservaciones(observaciones);
        e.setEstado("REALIZADA");
        // guardar evidencia (opcional)
        if (evidencia != null && !evidencia.isEmpty()) {
            String uploadsDir = "uploads/";
            String filename = System.currentTimeMillis() + "_" + evidencia.getOriginalFilename();
            java.nio.file.Path path = java.nio.file.Paths.get(uploadsDir + filename);
            java.nio.file.Files.createDirectories(path.getParent());
            evidencia.transferTo(path.toFile());
            e.setLugar(filename); // o usa campo evidenciaPath si lo prefieres
        }
        Long idUsuario = ctx.ensure(auth).idUsuario();
        e.setCreadoPor(idUsuario);
        evaluacionService.save(e);
        return "redirect:/tribunal/evaluaciones";
    }

}
