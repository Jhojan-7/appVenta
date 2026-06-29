package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Calidad;
import pe.edu.unasam.salesapp.services.CalidadService;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/calidad_productos")
public class calidadController {

    private final CalidadService calidadService;


    @GetMapping
    public String listar(Model model) {
        poblarModel(model, new Calidad(), null);
        return "calidad";
    }

    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable Integer id, Model model) {
        Calidad calidad = calidadService.buscarPorId(id).orElseGet(Calidad::new);
        poblarModel(model, calidad, id);
        return "calidad";
    }

    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/calidad_productos";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Calidad calidad, RedirectAttributes ra) {
        calidadService.guardar(calidad);
        mostrarToast(ra, "Calidad guardada correctamente", "success");
        return "redirect:/calidad_productos";
    }

    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id,
                            @ModelAttribute Calidad calidad,
                            RedirectAttributes ra) {
        calidad.setIdCalidadProducto(id);
        calidadService.guardar(calidad);
        mostrarToast(ra, "Calidad actualizada correctamente", "success");
        return "redirect:/calidad_productos";
    }


    /* ── helpers ── */

    private void poblarModel(Model model, Calidad calidad, Integer idEditando) {
        List<Calidad> calidades = calidadService.listarTodas();
        model.addAttribute("calidad_producto", calidad);
        model.addAttribute("id_editando", idEditando);
        model.addAttribute("calidades", calidades);
        model.addAttribute("total_niveles", calidades.size());
        model.addAttribute("con_productos", 0L);
    }

    private void mostrarToast(RedirectAttributes ra, String msg, String tipo) {
        ra.addFlashAttribute("toast_msg", msg);
        ra.addFlashAttribute("toast_type", tipo);
    }
}