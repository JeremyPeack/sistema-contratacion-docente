package ec.edu.uteq.contratacion.controller;

import ec.edu.uteq.contratacion.entity.Convocatoria;
import ec.edu.uteq.contratacion.repository.ConvocatoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/convocatorias")   // <- antes era /admin/convocatorias/gestionar
@RequiredArgsConstructor
public class AdminGestionConvocatoriaController {

    private final ConvocatoriaRepository repo;
    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/gestionar")
    public String listar(Model model) {
        model.addAttribute("convocatorias", repo.findAll());
        return "admin/convocatorias/gestionar";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam String estado) {
        Convocatoria c = repo.findById(id).orElseThrow();
        c.setEstado(estado.toUpperCase());
        repo.save(c);
        return "redirect:/admin/convocatorias/gestionar";
    }

    @GetMapping("/{id}")
    public String verDetalle(@PathVariable Long id, Model model) {
        Convocatoria c = repo.findById(id).orElseThrow();
        model.addAttribute("convocatoria", c);
        return "admin/convocatorias/detalle";
    }

    @GetMapping("/{id}/documentos")
    public String verDocs(@PathVariable Long id, Model model) {
        var c = repo.findById(id).orElseThrow();
        model.addAttribute("convocatoria", c);
        model.addAttribute("docs", java.util.List.of());
        return "admin/convocatorias/documentos";
    }



    @GetMapping("/aprobaciones")
    public String verHistorialAprobaciones(Model model) {
        var aprobadas   = jdbcTemplate.queryForList("SELECT * FROM fn_historial_aprobaciones()");
        var observadas  = jdbcTemplate.queryForList("SELECT * FROM fn_historial_observaciones()");
        model.addAttribute("aprobaciones", aprobadas);
        model.addAttribute("observadas", observadas);
        return "admin/convocatorias/aprobaciones";
    }
    // dentro del controlador que sirve /admin/convocatorias/aprobaciones
    @GetMapping("/aprobaciones/export.csv")
    public void exportarAprobacionesCsv(HttpServletResponse resp) throws IOException {
        var aprob = jdbcTemplate.queryForList("SELECT * FROM fn_historial_aprobaciones()");
        var obs   = jdbcTemplate.queryForList("SELECT * FROM fn_historial_observaciones()");

        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=aprobaciones.csv");

        var w = resp.getWriter();
        // sección aprobadas
        w.println("APROBADAS");
        w.println("numero_convocatoria,titulo,fecha,aprobado_por,observacion");
        for (var r : aprob) {
            w.printf("%s,%s,%s,%s,%s%n",
                    r.get("numero_convocatoria"),
                    r.get("titulo"),
                    r.get("fecha_aprobacion"),
                    r.getOrDefault("aprobado_por", r.get("username")),
                    r.get("observacion"));
        }
        // sección rechazadas / mod. requerida
        w.println();
        w.println("RECHAZADAS / MODIFICACION");
        w.println("numero_convocatoria,titulo,fecha,estado,revisado_por,observacion");
        for (var r : obs) {
            w.printf("%s,%s,%s,%s,%s,%s%n",
                    r.get("numero_convocatoria"),
                    r.get("titulo"),
                    r.getOrDefault("fecha_aprobacion", r.get("fecha")),
                    r.get("estado"),
                    r.getOrDefault("revisado_por", r.getOrDefault("aprobado_por", r.get("username"))),
                    r.getOrDefault("observacion", r.get("observaciones")));
        }
        w.flush();
    }



}
