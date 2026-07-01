package pe.edu.unasam.salesapp.controllers;

import pe.edu.unasam.salesapp.entities.Cargos;
import pe.edu.unasam.salesapp.services.CargosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/cargos")
public class CargosController {

    private final CargosService cargosService;

    @Autowired
    public CargosController(CargosService cargosService) {
        this.cargosService = cargosService;
    }

    /**
     * Lista todos los cargos y prepara el objeto para el formulario (Creación/Edición).
     */
    @GetMapping
    public String listarCargos(Model model) {
        List<Cargos> lista = cargosService.listarTodos();
        model.addAttribute("listarcargos", lista);

        // Si no viene un objeto "cargoObj" desde el método de redirección por error, creamos uno nuevo
        if (!model.containsAttribute("cargoObj")) {
            model.addAttribute("cargoObj", new Cargos());
        }
        return "cargos";
    }

    /**
     * Carga los datos de un cargo existente en el formulario para su edición.
     */
    @GetMapping("/editar/{id}")
    public String editarCargo(@PathVariable("id") Integer id, Model model, RedirectAttributes redirectAttributes) {
        Cargos cargoAEditar = cargosService.buscarPorId(id);
        if (cargoAEditar == null) {
            redirectAttributes.addFlashAttribute("error", "El cargo especificado no existe.");
            return "redirect:/cargos";
        }

        // Enviamos el objeto encontrado como "cargoObj" para rellenar el formulario
        redirectAttributes.addFlashAttribute("cargoObj", cargoAEditar);
        return "redirect:/cargos";
    }

    /**
     * Registra o modifica un cargo.
     */
    @PostMapping("/guardar")
    public String guardarCargo(
            @ModelAttribute("cargoObj") Cargos cargos,
            RedirectAttributes redirectAttributes) {

        try {
            // Validaciones básicas de negocio
            if (cargos.getCargo() == null || cargos.getCargo().trim().isEmpty()) {
                throw new IllegalArgumentException("Ingrese el nombre del cargo.");
            }
            if (cargos.getSueldo() == null || cargos.getSueldo().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("El sueldo debe ser mayor a cero.");
            }

            cargosService.guardar(cargos);
            redirectAttributes.addFlashAttribute("mensaje", "Cargo procesado correctamente.");
            return "redirect:/cargos";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage() != null ? e.getMessage() : "Ocurrió un error inesperado.");
            redirectAttributes.addFlashAttribute("cargoObj", cargos); // Mantiene los datos ingresados
            return "redirect:/cargos";
        }
    }

    /**
     * Elimina un cargo por su ID.
     */
    @GetMapping("/eliminar/{id}")
    public String eliminarCargo(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            cargosService.eliminar(id); // Asegúrate de tener este método implementado en tu Service
            redirectAttributes.addFlashAttribute("mensaje", "Cargo eliminado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo eliminar el cargo. Posiblemente esté asignado a un colaborador.");
        }
        return "redirect:/cargos";
    }
}