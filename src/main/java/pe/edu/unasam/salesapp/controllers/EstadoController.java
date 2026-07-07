package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Estado;
import pe.edu.unasam.salesapp.services.EstadoService;
import pe.edu.unasam.salesapp.services.ResultadoOperacion;

@Controller
@RequiredArgsConstructor
@RequestMapping("/estados")
public class EstadoController {

    private final EstadoService estadoService;

    @GetMapping
    public String listar(Model model) {
        estadoService.poblarModelFormulario(model, new Estado(), null);
        return "EstadoProducto";
    }

    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable Integer id, Model model) {
        Estado estado = estadoService.buscarPorId(id).orElseGet(Estado::new);
        estadoService.poblarModelFormulario(model, estado, id);
        return "EstadoProducto";
    }

    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/estados";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam(required = false) Integer idEstadoProducto,
                          @RequestParam String estado,
                          RedirectAttributes ra) {
        ResultadoOperacion resultado = estadoService.registrar(idEstadoProducto, estado);
        ra.addFlashAttribute("toast_msg", resultado.getMensaje());
        ra.addFlashAttribute("toast_type", resultado.getTipo());
        return "redirect:/estados";
    }

    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id,
                            @RequestParam String estado,
                            RedirectAttributes ra) {
        ResultadoOperacion resultado = estadoService.actualizar(id, estado);
        ra.addFlashAttribute("toast_msg", resultado.getMensaje());
        ra.addFlashAttribute("toast_type", resultado.getTipo());
        return "redirect:/estados";
    }
}