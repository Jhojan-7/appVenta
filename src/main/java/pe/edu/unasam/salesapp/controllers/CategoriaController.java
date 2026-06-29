package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Categoria;
import pe.edu.unasam.salesapp.repository.CategoriaRepository;
import pe.edu.unasam.salesapp.repository.ProductoRepository;
import pe.edu.unasam.salesapp.services.CategoriaService;
import java.util.Map;
import java.util.stream.Collectors;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;
    private final ProductoRepository productoRepository;


    @GetMapping
    public String listar(Model model) {
        poblarModel(model, new Categoria(), null);
        return "categorias";
    }

    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable Integer id, Model model) {
        Categoria categoria = categoriaService.buscarPorId(id).orElseGet(Categoria::new);
        poblarModel(model, categoria, id);
        return "categorias";
    }

    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/categorias";
    }



    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Categoria categoria, RedirectAttributes ra) {
        if (categoria.getNombre() == null || categoria.getNombre().isBlank()) {
            mostrarToast(ra, "La categoría no puede estar vacía", "error");
            return "redirect:/categorias";
        }
        categoriaService.guardar(categoria);
        mostrarToast(ra, "Categoría guardada correctamente", "success");
        return "redirect:/categorias";
    }

    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id,
                            @ModelAttribute Categoria categoria,
                            RedirectAttributes ra) {
        categoria.setIdCategoria(id);
        categoriaService.guardar(categoria);
        mostrarToast(ra, "Categoría actualizada correctamente", "success");
        return "redirect:/categorias";
    }

    /* ── helpers ── */

    private void poblarModel(Model model, Categoria categoria, Integer idEditando) {
        List<Categoria> categorias = categoriaService.listarTodas();

        Map<Integer, Long> conteo = productoRepository.contarPorCategoria()
                .stream()
                .collect(Collectors.toMap(
                        r -> (Integer) r[0],
                        r -> (Long) r[1]
                ));

        categorias.forEach(c -> c.setTotalProductos(
                conteo.getOrDefault(c.getIdCategoria(), 0L)
        ));

        model.addAttribute("categoria", categoria);
        model.addAttribute("id_editando", idEditando);
        model.addAttribute("categorias", categorias);
        model.addAttribute("total_categorias", categorias.size());
        model.addAttribute("con_productos", conteo.values().stream().mapToLong(Long::longValue).sum());
    }

    private void mostrarToast(RedirectAttributes ra, String msg, String tipo) {
        ra.addFlashAttribute("toast_msg", msg);
        ra.addFlashAttribute("toast_type", tipo);
    }
}