package pe.edu.unasam.salesapp.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    @GetMapping("/dueno")
    public String mostrarDashboardDueno() {
        // Asegúrate de que el nombre aquí coincida EXACTAMENTE con tu archivo en 'templates'
        // Si tu archivo se llama dashboardDueno.html
        return "dashboardDueno";
    }
    @GetMapping("/cajero")
    public String mostrarDashboardCajero() {
        // Asegúrate de que el nombre aquí coincida EXACTAMENTE con tu archivo en 'templates'
        // Si tu archivo se llama dashboardCajero.html
        return "dashboardCajero";
    }
}