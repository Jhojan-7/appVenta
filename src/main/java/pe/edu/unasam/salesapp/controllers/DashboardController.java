package pe.edu.unasam.salesapp.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/owner")
public class DashboardController {

    @GetMapping("/dashboard")
    public String mostrarDashboardDueño() {
        // Asegúrate de que el nombre aquí coincida EXACTAMENTE con tu archivo en 'templates'
        // Si tu archivo se llama dashboardDueno.html, pon "dashboardDueno"
        return "dashboardDueno";
    }
}