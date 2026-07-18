package pe.edu.unasam.salesapp.controllers;

import pe.edu.unasam.salesapp.entities.Cargos;
import pe.edu.unasam.salesapp.services.CargosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/cargos")
public class CargosController {

    private final CargosService cargosService;

    @Autowired
    public CargosController(CargosService cargosService) {
        this.cargosService = cargosService;
    }

    @GetMapping
    public String listarCargos(Model model) {
        model.addAttribute("listarcargos", cargosService.listarTodos());

        if (!model.containsAttribute("cargoObj")) {
            model.addAttribute("cargoObj", new Cargos());
        }
        return "cargos";
    }

    @GetMapping("/editar/{id}")
    public String editarCargo(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            Cargos cargoAEditar = cargosService.buscarPorId(id);
            redirectAttributes.addFlashAttribute("cargoObj", cargoAEditar);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", "El cargo especificado no existe.");
        }
        return "redirect:/cargos";
    }

    @PostMapping("/guardar")
    public String guardarCargo(@ModelAttribute("cargoObj") Cargos cargos, RedirectAttributes redirectAttributes) {
        try {
            cargosService.guardar(cargos);
            redirectAttributes.addFlashAttribute("mensajeExito", "Cargo procesado correctamente.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            redirectAttributes.addFlashAttribute("cargoObj", cargos);
        }
        return "redirect:/cargos";
    }
}
