package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Producto; // <-- IMPORTANTE: Agregar este import
import pe.edu.unasam.salesapp.repository.CalidadProductoRepository;
import pe.edu.unasam.salesapp.repository.CategoriaProductoRepository;
import pe.edu.unasam.salesapp.repository.EstadoProductoRepository;
import pe.edu.unasam.salesapp.services.ProductoService;

import java.util.List;

@Controller
@RequestMapping("/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final CategoriaProductoRepository categoriaProductoRepository; // <-- Corregido
    private final CalidadProductoRepository calidadProductoRepository;
    private final EstadoProductoRepository estadoProductoRepository;
    private final ProductoService productoService;


    /* ==========================================================
       Mostrar listado principal
       ========================================================== */
    @GetMapping
    public String listar(Model model) {
        poblarModel(model, new Producto(), null);
        return "productos";
    }


    /* ==========================================================
       Cargar producto para edición
       ========================================================== */
    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable String id, Model model) {

        Producto producto = productoService.buscarPorId(id)
                .orElseGet(Producto::new);

        poblarModel(model, producto, id);

        return "productos";
    }


    /* ==========================================================
       Guardar nuevo producto
       ========================================================== */
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Producto producto,
                          RedirectAttributes ra) {

        if (producto.getIdProducto() == null || producto.getIdProducto().isBlank()) {
            producto.setIdProducto(generarCodigoProducto());
        }

        productoService.guardar(producto);

        mostrarToast(
                ra,
                "Producto guardado correctamente con código: " + producto.getIdProducto(),
                "success"
        );

        return "redirect:/productos";
    }


    /* ==========================================================
       Modificar producto
       ========================================================== */
    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable String id,
                            @ModelAttribute Producto producto,
                            RedirectAttributes ra) {

        producto.setIdProducto(id);

        productoService.guardar(producto);

        mostrarToast(
                ra,
                "Producto actualizado correctamente",
                "success"
        );

        return "redirect:/productos";
    }


    /* ==========================================================
       Cancelar edición
       ========================================================== */
    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/productos";
    }


    /* ==========================================================
       Cargar información del dashboard
       ========================================================== */
    private void poblarModel(Model model,
                             Producto producto,
                             String idEditando) {

        List<Producto> productos = productoService.listarTodos();

        model.addAttribute("producto", producto);
        model.addAttribute("idEditando",
                (idEditando == null || idEditando.isBlank()) ? null : idEditando);

        model.addAttribute("productos", productos);

        cargarCatalogos(model);
        cargarEstadisticas(model, productos);
    }


    /* ==========================================================
       Catálogos para los combos
       ========================================================== */
    private void cargarCatalogos(Model model) {

        // CORREGIDO: Se cambió 'categoriaRepository' por 'categoriaProductoRepository'
        model.addAttribute("categorias", categoriaProductoRepository.findAll());
        model.addAttribute("calidades", calidadProductoRepository.findAll());
        model.addAttribute("estados", estadoProductoRepository.findAll());

    }


    /* ==========================================================
       Tarjetas estadísticas del dashboard
       ========================================================== */
    private void cargarEstadisticas(Model model,
                                    List<Producto> productos) {

        long totalProductos = productos.size();

        long disponibles = productos.stream()
                .filter(producto ->
                        producto.getEstadoProducto() != null &&
                                "Disponible".equalsIgnoreCase(producto.getEstadoProducto().getEstado()))
                .count();

        long stockBajo = productos.stream()
                .filter(producto ->
                        producto.getStock() != null &&
                                producto.getStockMinimo() != null &&
                                producto.getStock() <= producto.getStockMinimo())
                .count();

        double valorInventario = productos.stream()
                .mapToDouble(producto ->
                        (producto.getStock() == null ? 0 : producto.getStock()) *
                                (producto.getPrecioCompra() == null ? 0 : producto.getPrecioCompra()))
                .sum();

        model.addAttribute("totalProductos", totalProductos);
        model.addAttribute("disponibles", disponibles);
        model.addAttribute("stockBajo", stockBajo);
        model.addAttribute("valorInventario",
                String.format("%.2f", valorInventario));

    }


    /* ==========================================================
       Generar código del producto
       ========================================================== */
    private String generarCodigoProducto() {

        int siguienteNumero = productoService.listarTodos().size() + 1;

        return String.format("P%04d", siguienteNumero);

    }


    /* ==========================================================
       Mensajes Toast
       ========================================================== */
    private void mostrarToast(RedirectAttributes ra,
                              String mensaje,
                              String tipo) {

        ra.addFlashAttribute("toastMsg", mensaje);
        ra.addFlashAttribute("toastType", tipo);

    }
}