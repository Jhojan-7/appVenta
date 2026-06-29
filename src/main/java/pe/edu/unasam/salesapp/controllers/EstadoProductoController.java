package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.EstadoProducto;
import pe.edu.unasam.salesapp.services.EstadoProductoService;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/estados")
public class EstadoProductoController {

    private final EstadoProductoService estadoProductoService;


    @GetMapping
    public String listar(Model model) {
        poblarModel(model, new EstadoProducto(), null);
        return "EstadoProducto";
    }

    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable Integer id, Model model) {
        EstadoProducto estado = estadoProductoService.buscarPorId(id).orElseGet(EstadoProducto::new);
        poblarModel(model, estado, id);
        return "estado_producto";
    }

    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/estados";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute EstadoProducto estado, RedirectAttributes ra) {
        estadoProductoService.guardar(estado);
        mostrarToast(ra, "Estado guardado correctamente", "success");
        return "redirect:/estados";
    }

    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id,
                            @ModelAttribute EstadoProducto estado,
                            RedirectAttributes ra) {
        estado.setIdEstadoProducto(id);
        estadoProductoService.guardar(estado);
        mostrarToast(ra, "Estado actualizado correctamente", "success");
        return "redirect:/estados";
    }


    /* ── helpers ── */

    private void poblarModel(Model model, EstadoProducto estado, Integer idEditando) {
        List<EstadoProducto> estados = estadoProductoService.listarTodos();
        model.addAttribute("estado_producto", estado);
        model.addAttribute("id_editando", idEditando);
        model.addAttribute("estados", estados);
        model.addAttribute("total_estados", estados.size());
        model.addAttribute("con_productos", 0L);
    }

    private void mostrarToast(RedirectAttributes ra, String msg, String tipo) {
        ra.addFlashAttribute("toast_msg", msg);
        ra.addFlashAttribute("toast_type", tipo);
    }
}