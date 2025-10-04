package ec.edu.uteq.contratacion.controller;

import ec.edu.uteq.contratacion.dto.ConvocatoriaListadoDTO;
import ec.edu.uteq.contratacion.dto.ConvocatoriaPostulantesDTO;
import ec.edu.uteq.contratacion.service.ReportesConvocatoriaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/convocatorias")
public class ReportesConvocatoriaController {

    private final ReportesConvocatoriaService service;

    public ReportesConvocatoriaController(ReportesConvocatoriaService service) {
        this.service = service;
    }

    @GetMapping
    public String listado(Model model, HttpServletRequest req) {
        List<ConvocatoriaListadoDTO> convocatorias = service.listarConvocatorias();
        List<ConvocatoriaPostulantesDTO> postulantes = service.listarPostulantesPorConvocatoria();

        model.addAttribute("items", convocatorias);
        model.addAttribute("postulantesData", postulantes);

        // Para marcar el menú activo en el sidebar
        model.addAttribute("activeMenu", "reportes");
        model.addAttribute("activeSub", "reportes-convocatorias");

        model.addAttribute("pageTitle", "Reportes · Convocatorias");
        return "admin/reporte_convocatoria";
    }
}