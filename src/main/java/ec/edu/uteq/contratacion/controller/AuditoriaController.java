package ec.edu.uteq.contratacion.controller;

import ec.edu.uteq.contratacion.repository.AuditoriaRepository;
import ec.edu.uteq.contratacion.service.AuditoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

// paquete ec.edu.uteq.contratacion.controller
@Controller
@RequestMapping("/admin/auditoria")
@RequiredArgsConstructor
public class AuditoriaController {

    private final AuditoriaService auditoriaService; // o tu repo

    @GetMapping("/usuarios")
    public String auditoriaUsuarios(Model model){
        model.addAttribute("titulo", "Auditoría de usuarios");
        model.addAttribute("active", "auditoria-usuarios");
        model.addAttribute("logs", auditoriaService.listarUsuarios()); // List<AuditoriaLog>
        return "admin/auditoria_usuario";
    }


}