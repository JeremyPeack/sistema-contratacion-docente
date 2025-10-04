package ec.edu.uteq.contratacion.controller;

import ec.edu.uteq.contratacion.entity.AprobacionSolicitud;
import ec.edu.uteq.contratacion.entity.SolicitudConvocatoria;
import ec.edu.uteq.contratacion.repository.AprobacionSolicitudRepository;
import ec.edu.uteq.contratacion.repository.SolicitudConvocatoriaRepository;
import ec.edu.uteq.contratacion.repository.UsuarioRepository;
import ec.edu.uteq.contratacion.service.RectorDecisionService;
import ec.edu.uteq.contratacion.service.PostulacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.HashMap;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/rector")
@RequiredArgsConstructor
public class RectorAdminController {

    private final SolicitudConvocatoriaRepository solicitudRepo;
    private final AprobacionSolicitudRepository aprobRepo;
    private final UsuarioRepository usuarioRepo;
    private final RectorDecisionService rectorService;
    private final PostulacionService postulacionService;
    private final JdbcTemplate jdbc;

    /** Para el sidebar: fija el rol visual del layout */
    @ModelAttribute
    public void comunes(Model model) {
        model.addAttribute("ctxRole", "RECTOR");
    }

    /** Dashboard */
    @GetMapping
    public String dashboard(Model model) {
        Map<String, Long> stats = new HashMap<>();
        stats.put("enviadas",      solicitudRepo.countEnviadas());
        stats.put("aprobadas",     solicitudRepo.countAprobadas());
        stats.put("rechazadas",    solicitudRepo.countRechazadas());
        stats.put("modificaciones",solicitudRepo.countModificaciones());

        model.addAttribute("stats", stats);
        model.addAttribute("titulo", "Panel Rector Administrativo");
        model.addAttribute("active","rec-inicio");
        model.addAttribute("isRec", true);
        return "rector_admin/dashboard";
    }

    /** Lista ENVIADAS */
    @GetMapping("/convocatorias")
    public String lista(Model model) {
        List<SolicitudConvocatoria> items = solicitudRepo.findByEstado("ENVIADA");
        model.addAttribute("items", items);
        model.addAttribute("titulo", "Convocatorias para aprobación");
        model.addAttribute("active","rec-conv");
        model.addAttribute("isRec", true);
        return "rector_admin/convocatorias_lista";
    }

    /** Detalle */
    @GetMapping("/convocatorias/{id}")
    public String detalle(@PathVariable Long id, Model model, RedirectAttributes ra) {
        SolicitudConvocatoria sc = solicitudRepo.findById(id).orElse(null);
        if (sc == null) {
            ra.addFlashAttribute("error", "Convocatoria no encontrada.");
            return "redirect:/rector/convocatorias";
        }
        List<AprobacionSolicitud> historial = aprobRepo.findByIdSolicitudOrderByFechaAprobacionDesc(id);
        model.addAttribute("convocatoria", sc);
        model.addAttribute("historial", historial);
        model.addAttribute("titulo", "Detalle de convocatoria");
        model.addAttribute("active","rec-conv");
        model.addAttribute("isRec", true);
        return "rector_admin/convocatoria_detalle";
    }

    /** Formularios de decisión */
    @GetMapping("/convocatorias/aprobar/{id}")
    public String formAprobar(@PathVariable Long id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("accion", "APROBADA");
        model.addAttribute("titulo", "Aprobar convocatoria");
        model.addAttribute("active","rec-conv");
        model.addAttribute("isRec", true);
        return "rector_admin/aprobar_form";
    }

    @GetMapping("/convocatorias/rechazar/{id}")
    public String formRechazar(@PathVariable Long id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("accion", "RECHAZADA");
        model.addAttribute("titulo", "Rechazar convocatoria");
        model.addAttribute("active","rec-conv");
        model.addAttribute("isRec", true);
        return "rector_admin/aprobar_form";
    }

    @GetMapping("/convocatorias/modificar/{id}")
    public String formModificar(@PathVariable Long id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("accion", "MODIFICACION_REQUERIDA");
        model.addAttribute("titulo", "Solicitar modificación");
        model.addAttribute("active","rec-conv");
        model.addAttribute("isRec", true);
        return "rector_admin/aprobar_form";
    }

    /** Procesar decisión (servicio con lock & función SQL) */
    @PostMapping("/convocatorias/procesar")
    public String procesar(@RequestParam Long id,
                           @RequestParam String accion,
                           @RequestParam String observacion,
                           Authentication auth,
                           RedirectAttributes ra) {
        Long idUsuario = usuarioRepo.idByUsername(auth.getName());
        try {
            rectorService.decidir(id, idUsuario, accion, observacion);
            ra.addFlashAttribute("ok", "Convocatoria procesada exitosamente.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/rector/convocatorias";
    }

    /** Historial del rector */
    @GetMapping("/historial")
    public String historial(Authentication auth, Model model) {
        Long idUsuario = usuarioRepo.idByUsername(auth.getName());
        List<AprobacionSolicitud> aprob = aprobRepo.historialDelRector(idUsuario);
        model.addAttribute("aprobaciones", aprob);
        model.addAttribute("titulo", "Historial de aprobaciones");
        model.addAttribute("active","rec-hist");
        model.addAttribute("isRec", true);
        return "rector_admin/historial_aprobaciones";
    }

    // ==================== MÉTODOS PARA POSTULACIONES ====================

    /** Vista principal: Lista de convocatorias con conteo de postulantes */
    @GetMapping("/postulaciones")
    public String verConvocatoriasConPostulantes(Model model) {
        try {
            List<Map<String, Object>> convocatorias = postulacionService.obtenerConvocatoriasConPostulantes();
            model.addAttribute("convocatorias", convocatorias);
            model.addAttribute("titulo", "Convocatorias con Postulantes");
            model.addAttribute("active", "rec-post");
            model.addAttribute("isRec", true);
            return "rector_admin/postulaciones"; // Usar template existente
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar las convocatorias: " + e.getMessage());
            model.addAttribute("convocatorias", List.of());
            return "rector_admin/convocatorias_postulantes";
        }
    }

    /** Lista detallada de todas las postulaciones (vista alternativa) */
    @GetMapping("/postulaciones/detalladas")
    public String verPostulacionesDetalladas(Model model) {
        try {
            List<Map<String, Object>> postulaciones = postulacionService.obtenerPostulacionesRecibidas();
            model.addAttribute("postulaciones", postulaciones);
            model.addAttribute("titulo", "Postulaciones Recibidas (Detalladas)");
            model.addAttribute("active", "rec-post");
            model.addAttribute("isRec", true);
            return "rector_admin/postulaciones_detalladas";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar las postulaciones: " + e.getMessage());
            model.addAttribute("postulaciones", List.of());
            return "rector_admin/postulaciones_detalladas";
        }
    }

    /** Ver postulantes de una convocatoria específica */
    @GetMapping("/convocatorias/{id}/postulantes")
    public String verPostulantesConvocatoria(@PathVariable Long id, Model model) {
        try {
            List<Map<String, Object>> postulantes = postulacionService.obtenerPostulantesPorConvocatoria(id);
            Map<String, Object> convocatoria = postulacionService.obtenerDetalleConvocatoria(id);

            model.addAttribute("postulantes", postulantes);
            model.addAttribute("convocatoria", convocatoria);
            model.addAttribute("titulo", "Postulantes de la convocatoria");
            model.addAttribute("active", "rec-conv");
            model.addAttribute("isRec", true);
            return "rector_admin/postulantes_convocatoria";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar postulantes: " + e.getMessage());
            return "redirect:/rector/convocatorias";
        }
    }

    /** Ver perfil detallado de un postulante específico */
    @GetMapping("/postulantes/detalle/{idPostulacion}")
    public String verDetallePostulante(@PathVariable Long idPostulacion, Model model) {
        try {
            Map<String, Object> detalle = postulacionService.obtenerDetallePostulacion(idPostulacion);
            if (detalle == null) {
                model.addAttribute("error", "Postulante no encontrado");
                return "redirect:/rector/postulaciones";
            }

            model.addAttribute("perfil", detalle);
            model.addAttribute("titulo", "Perfil del Postulante");
            model.addAttribute("active", "rec-post");
            model.addAttribute("isRec", true);
            return "rector_admin/postulante_perfil";
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar el perfil: " + e.getMessage());
            return "redirect:/rector/postulaciones";
        }
    }

    // ==================== ACCIONES SOBRE POSTULANTES ====================

    /** Aprobar postulante */
    @PostMapping("/postulantes/aprobar/{idPostulacion}")
    public String aprobarPostulante(@PathVariable Long idPostulacion,
                                    RedirectAttributes redirectAttributes) {
        try {
            postulacionService.aprobarPostulacion(idPostulacion);
            redirectAttributes.addFlashAttribute("ok", "Postulante aprobado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al aprobar el postulante: " + e.getMessage());
        }
        return "redirect:/rector/postulaciones";
    }

    /** Rechazar postulante */
    @PostMapping("/postulantes/rechazar/{idPostulacion}")
    public String rechazarPostulante(@PathVariable Long idPostulacion,
                                     @RequestParam String observaciones,
                                     RedirectAttributes redirectAttributes) {
        try {
            postulacionService.rechazarPostulacion(idPostulacion, observaciones);
            redirectAttributes.addFlashAttribute("ok", "Postulante rechazado");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al rechazar el postulante: " + e.getMessage());
        }
        return "redirect:/rector/postulaciones";
    }

    /** Marcar como en revisión */
    @PostMapping("/postulantes/revision/{idPostulacion}")
    public String marcarEnRevision(@PathVariable Long idPostulacion,
                                   RedirectAttributes redirectAttributes) {
        try {
            postulacionService.marcarEnRevision(idPostulacion);
            redirectAttributes.addFlashAttribute("ok", "Postulante marcado como 'En Revisión'");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el estado: " + e.getMessage());
        }
        return "redirect:/rector/postulaciones";
    }

    /** Validar postulante usando función SQL */
    @PostMapping("/postulante/validar")
    public String validarPostulante(@RequestParam Long idPostulacion,
                                    @RequestParam String estado,
                                    @RequestParam(required = false) String observacion,
                                    Authentication auth,
                                    RedirectAttributes attrs) {
        Long idUsuarioRector = usuarioRepo.idByUsername(auth.getName());
        jdbc.update("SELECT fn_validar_postulacion(?, ?, ?, ?)",
                idPostulacion, idUsuarioRector, estado, observacion);
        attrs.addFlashAttribute("ok", "Evaluación registrada correctamente.");
        return "redirect:/rector/postulaciones";
    }

    // ==================== ENDPOINTS AJAX EXISTENTES ====================

    /** Endpoint AJAX para obtener postulantes de una convocatoria */
    @GetMapping("/convocatorias/{id}/postulantes-ajax")
    @ResponseBody
    public List<Map<String, Object>> obtenerPostulantesAjax(@PathVariable Long id) {
        return postulacionService.obtenerPostulantesPorConvocatoria(id);
    }

    /** Endpoint AJAX para obtener detalle de un postulante */


    // ==================== NUEVOS ENDPOINTS AJAX PARA EL FRONTEND ====================

    /** NUEVO: Endpoint AJAX que necesita el frontend JavaScript */
    @GetMapping("/convocatorias/{idConvocatoria}/postulantes/ajax")
    @ResponseBody
    public List<Map<String, Object>> obtenerPostulantesParaModal(@PathVariable Long idConvocatoria) {
        return postulacionService.obtenerPostulantesPorConvocatoria(idConvocatoria);
    }

    /** NUEVO: Endpoint AJAX para detalle completo del postulante */
    @GetMapping("/postulantes/detalle/{idPostulacion}/ajax")
    @ResponseBody
    public Map<String, Object> obtenerDetalleCompletoPostulante(@PathVariable Long idPostulacion) {
        return postulacionService.obtenerDetallePostulacion(idPostulacion);
    }

    /** NUEVO: Endpoint AJAX para aprobar postulante */
    @PostMapping("/postulantes/{idPostulacion}/aprobar")
    @ResponseBody
    public ResponseEntity<Map<String, String>> aprobarPostulanteAjax(@PathVariable Long idPostulacion) {
        try {
            postulacionService.aprobarPostulacion(idPostulacion);
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Postulante aprobado exitosamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Error al aprobar postulante: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /** NUEVO: Endpoint AJAX para marcar en revisión */
    @PostMapping("/postulantes/{idPostulacion}/revision")
    @ResponseBody
    public ResponseEntity<Map<String, String>> marcarEnRevisionAjax(@PathVariable Long idPostulacion) {
        try {
            postulacionService.marcarEnRevision(idPostulacion);
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Postulante marcado como en revisión");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Error al marcar en revisión: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /** NUEVO: Endpoint AJAX para rechazar postulante */
    @PostMapping("/postulantes/{idPostulacion}/rechazar")
    @ResponseBody
    public ResponseEntity<Map<String, String>> rechazarPostulanteAjax(@PathVariable Long idPostulacion,
                                                                      @RequestBody Map<String, String> request) {
        try {
            String motivo = request.get("motivo");
            if (motivo == null || motivo.trim().isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("status", "error");
                response.put("message", "El motivo del rechazo es obligatorio");
                return ResponseEntity.badRequest().body(response);
            }

            postulacionService.rechazarPostulacion(idPostulacion, motivo);
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Postulante rechazado exitosamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Error al rechazar postulante: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}