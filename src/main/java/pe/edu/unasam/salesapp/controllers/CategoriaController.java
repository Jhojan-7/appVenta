package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.CategoriaProducto;
import pe.edu.unasam.salesapp.repository.ProductoRepository;
import pe.edu.unasam.salesapp.repository.CategoriaProductoRepository;
import pe.edu.unasam.salesapp.services.CategoriaProductoService;

import java.util.List;

@Controller
@RequestMapping("/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaProductoService categoriaProductoService;
    private final ProductoRepository productoRepository;

    /* ──────────────────────────────────────────────────────────────
     * Listar categorías
     * ────────────────────────────────────────────────────────────── */
    @GetMapping
    public String listar(Model model) {
        poblarModel(model, new CategoriaProducto(), null);
        return "categorias";
    }

    /* ──────────────────────────────────────────────────────────────
     * Cargar categoría para edición
     * ────────────────────────────────────────────────────────────── */
    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable Integer id, Model model) {

        CategoriaProducto categoriaProducto = categoriaProductoService
                .buscarPorId(id)
                .orElseGet(CategoriaProducto::new);

        poblarModel(model, categoriaProducto, id);

        return "categorias";
    }

    /* ──────────────────────────────────────────────────────────────
     * Guardar nueva categoría
     * ────────────────────────────────────────────────────────────── */
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute CategoriaProducto categoriaProducto,
                          RedirectAttributes ra) {

        categoriaProductoService.guardar(categoriaProducto);

        ra.addFlashAttribute("toastMsg", "Categoría registrada correctamente");
        ra.addFlashAttribute("toastType", "success");

        return "redirect:/categorias";
    }

    /* ──────────────────────────────────────────────────────────────
     * Modificar categoría
     * ────────────────────────────────────────────────────────────── */
    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id,
                            @ModelAttribute CategoriaProducto categoriaProducto,
                            RedirectAttributes ra) {

        categoriaProducto.setIdCategoria(id);

        categoriaProductoService.guardar(categoriaProducto);

        ra.addFlashAttribute("toastMsg", "Categoría actualizada correctamente");
        ra.addFlashAttribute("toastType", "success");

        return "redirect:/categorias";
    }

    /* ──────────────────────────────────────────────────────────────
     * Cancelar edición
     * ────────────────────────────────────────────────────────────── */
    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/categorias";
    }

    /* ──────────────────────────────────────────────────────────────
     * Cargar información para la vista
     * ────────────────────────────────────────────────────────────── */
    private void poblarModel(Model model,
                             CategoriaProducto categoriaProducto,
                             Integer idEditando) {

        List<CategoriaProducto> categorias = categoriaProductoService.listarTodos();

        long totalCategorias = categorias.size();

        // Cuenta cuántas categorías tienen productos usando la relación en ProductoRepository
        long categoriasConProductos = categorias.stream()
                .filter(c ->
                        productoRepository.countByCategoria_IdCategoria(
                                c.getIdCategoria()) > 0)
                .count();

        long categoriasSinProductos = totalCategorias - categoriasConProductos;

        model.addAttribute("categoria", categoriaProducto); // Mantiene el nombre del atributo para Thymeleaf
        model.addAttribute("idEditando", idEditando);
        model.addAttribute("categorias", categorias);

        model.addAttribute("totalCategorias", totalCategorias);
        model.addAttribute("categoriasConProductos", categoriasConProductos);
        model.addAttribute("categoriasSinProductos", categoriasSinProductos);
    }
}