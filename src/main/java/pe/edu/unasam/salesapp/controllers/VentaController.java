package pe.edu.unasam.salesapp.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;

@Controller
public class VentaController {

    // ==========================================
    // RUTA 1: PUNTO DE VENTA
    // ==========================================
    @GetMapping("/ventas")
    public String probarVentas(Model model) {
        prepararCatalogos(model);
        model.addAttribute("vistaActiva", "view-ventas"); // Señal para el JS
        return "posIntegral";
    }

    // ==========================================
    // RUTA 2: MOVIMIENTOS
    // ==========================================
    @GetMapping("/movimiento")
    public String probarMovimientos(Model model) {
        prepararCatalogos(model);
        model.addAttribute("vistaActiva", "view-movimientos"); // Señal para el JS
        return "posIntegral";
    }

    // ==========================================
    // RUTA 3: CONTROL DE CAJA
    // ==========================================
    @GetMapping("/control")
    public String probarControlCaja(Model model) {
        prepararCatalogos(model);
        model.addAttribute("vistaActiva", "view-gestion-caja"); // Señal para el JS
        return "posIntegral";
    }

    // Método auxiliar para evitar repetir código
    private void prepararCatalogos(Model model) {
        model.addAttribute("comprobantes", new ArrayList<>());
        model.addAttribute("metodosPago", new ArrayList<>());
    }
}