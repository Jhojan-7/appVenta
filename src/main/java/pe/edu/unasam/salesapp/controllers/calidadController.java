package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Calidad;
import pe.edu.unasam.salesapp.services.CalidadService;
import pe.edu.unasam.salesapp.services.ResultadoOperacion;

@Controller
@RequiredArgsConstructor
@RequestMapping("/calidad_productos")
public class calidadController {

    private final CalidadService calidadService;

    @GetMapping
    public String listar(Model model) {
        calidadService.poblarModelFormulario(model, new Calidad(), null);
        return "calidad";
    }

    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable Integer id, Model model) {
        Calidad calidad = calidadService.buscarPorId(id).orElseGet(Calidad::new);
        calidadService.poblarModelFormulario(model, calidad, id);
        return "calidad";
    }

    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/calidad_productos";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Calidad calidad, RedirectAttributes ra) {
        ResultadoOperacion resultado = calidadService.registrar(calidad);
        ra.addFlashAttribute("toast_msg", resultado.getMensaje());
        ra.addFlashAttribute("toast_type", resultado.getTipo());
        return "redirect:/calidad_productos";
    }

    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id, @ModelAttribute Calidad calidad, RedirectAttributes ra) {
        ResultadoOperacion resultado = calidadService.actualizar(id, calidad);
        ra.addFlashAttribute("toast_msg", resultado.getMensaje());
        ra.addFlashAttribute("toast_type", resultado.getTipo());
        return "redirect:/calidad_productos";
    }
}