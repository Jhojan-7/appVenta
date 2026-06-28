package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.CategoriaProducto;
import pe.edu.unasam.salesapp.services.CategoriaProductoService;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaProductoService categoriaProductoService;


    @GetMapping
    public String listar(Model model) {
        poblarModel(model, new CategoriaProducto(), null);
        return "categorias";
    }

    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable Integer id, Model model) {
        CategoriaProducto categoria = categoriaProductoService.buscarPorId(id).orElseGet(CategoriaProducto::new);
        poblarModel(model, categoria, id);
        return "categorias";
    }

    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/categorias";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute CategoriaProducto categoria, RedirectAttributes ra) {
        categoriaProductoService.guardar(categoria);
        mostrarToast(ra, "Categoría guardada correctamente", "success");
        return "redirect:/categorias";
    }

    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id,
                            @ModelAttribute CategoriaProducto categoria,
                            RedirectAttributes ra) {
        categoria.setIdCategoria(id);
        categoriaProductoService.guardar(categoria);
        mostrarToast(ra, "Categoría actualizada correctamente", "success");
        return "redirect:/categorias";
    }


    /* ── helpers ── */

    private void poblarModel(Model model, CategoriaProducto categoria, Integer idEditando) {
        List<CategoriaProducto> categorias = categoriaProductoService.listarTodas();
        model.addAttribute("categoria", categoria);
        model.addAttribute("id_editando", idEditando);
        model.addAttribute("categorias", categorias);
        model.addAttribute("total_categorias", categorias.size());
        model.addAttribute("con_productos", 0L);
    }

    private void mostrarToast(RedirectAttributes ra, String msg, String tipo) {
        ra.addFlashAttribute("toast_msg", msg);
        ra.addFlashAttribute("toast_type", tipo);
    }
}