package ec.edu.uteq.contratacion.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String showDashboard() {
        return "dashboard"; // Le dice a Spring que busque el archivo dashboard.html en la carpeta de plantillas
    }
}