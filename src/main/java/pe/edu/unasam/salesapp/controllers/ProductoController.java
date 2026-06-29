package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Producto;
import pe.edu.unasam.salesapp.repository.CategoriaRepository;
import pe.edu.unasam.salesapp.repository.CalidadRepository;
import pe.edu.unasam.salesapp.repository.EstadoRepository;
import pe.edu.unasam.salesapp.services.ProductoService;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService productoService;
    private final CategoriaRepository categoriaProductoRepository;
    private final CalidadRepository calidadRepository;
    private final EstadoRepository estadoProductoRepository;


    @GetMapping
    public String listar(Model model) {
        poblarModel(model, new Producto(), null);
        return "productos";
    }

    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable String id, Model model) {
        Producto producto = productoService.buscarPorId(id).orElseGet(Producto::new);
        poblarModel(model, producto, id);
        return "productos";
    }

    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/productos";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Producto producto, RedirectAttributes ra) {
        if (producto.getNombreProducto() == null || producto.getNombreProducto().isBlank()
                || producto.getPrecioCompra() == null
                || producto.getPrecioVenta() == null) {
            mostrarToast(ra, "Complete los campos obligatorios", "error");
            return "redirect:/productos";
        }
        if (producto.getIdProducto() == null || producto.getIdProducto().isBlank()) {
            producto.setIdProducto(generarCodigo());
        }
        productoService.guardar(producto);
        mostrarToast(ra, "Producto guardado con código: " + producto.getIdProducto(), "success");
        return "redirect:/productos";
    }

    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable String id,
                            @ModelAttribute Producto producto,
                            RedirectAttributes ra) {
        producto.setIdProducto(id);
        productoService.guardar(producto);
        mostrarToast(ra, "Producto actualizado correctamente", "success");
        return "redirect:/productos";
    }


    /* ── helpers ── */

    private void poblarModel(Model model, Producto producto, String idEditando) {
        List<Producto> productos = productoService.listarTodos();

        model.addAttribute("producto", producto);
        model.addAttribute("idEditando", idEditando);
        model.addAttribute("productos", productos);

        model.addAttribute("categorias", categoriaProductoRepository.findAll());
        model.addAttribute("calidades",  calidadRepository.findAll());
        model.addAttribute("estados",    estadoProductoRepository.findAll());

        model.addAttribute("totalProductos", productos.size());

        long disponibles = productos.stream()
                .filter(p -> p.getEstadoProducto() != null &&
                        "Disponible".equalsIgnoreCase(p.getEstadoProducto().getEstado()))
                .count();
        model.addAttribute("disponibles", disponibles);

        long stockBajo = productos.stream()
                .filter(p -> p.getStock() != null && p.getStockMinimo() != null &&
                        p.getStock() <= p.getStockMinimo())
                .count();
        model.addAttribute("stockBajo", stockBajo);

        BigDecimal valorInventario = productos.stream()
                .map(p -> {
                    BigDecimal stock      = p.getStock() == null ? BigDecimal.ZERO : BigDecimal.valueOf(p.getStock());
                    BigDecimal precio     = p.getPrecioCompra() == null ? BigDecimal.ZERO : p.getPrecioCompra();
                    return stock.multiply(precio);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("valorInventario", String.format("%.2f", valorInventario));
    }

    private String generarCodigo() {
        int siguiente = productoService.listarTodos().size() + 1;
        return String.format("P%04d", siguiente);
    }

    private void mostrarToast(RedirectAttributes ra, String msg, String tipo) {
        ra.addFlashAttribute("toastMsg", msg);
        ra.addFlashAttribute("toastType", tipo);
    }
}