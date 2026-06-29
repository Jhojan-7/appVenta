package pe.edu.unasam.salesapp.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // Configura la ruta raíz ("/") y "/inicio" para que carguen el index.html
    @GetMapping({"/", "/inicio"})
    public String mostrarInicio() {
        // Spring Boot buscará automáticamente "index.html" en la carpeta templates
        return "index";
    }
}