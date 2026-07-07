package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Producto;
import pe.edu.unasam.salesapp.services.ProductoService;
import pe.edu.unasam.salesapp.services.ResultadoOperacion;

@Controller
@RequiredArgsConstructor
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    public String listar(Model model) {
        productoService.poblarModelFormulario(model, new Producto(), null);
        return "productos";
    }

    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable String id, Model model) {
        Producto producto = productoService.buscarPorId(id).orElseGet(Producto::new);
        productoService.poblarModelFormulario(model, producto, id);
        return "productos";
    }

    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/productos";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Producto producto, RedirectAttributes ra) {
        ResultadoOperacion resultado = productoService.registrar(producto);
        ra.addFlashAttribute("toastMsg", resultado.getMensaje());
        ra.addFlashAttribute("toastType", resultado.getTipo());
        return "redirect:/productos";
    }

    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable String id, @ModelAttribute Producto producto, RedirectAttributes ra) {
        ResultadoOperacion resultado = productoService.actualizar(id, producto);
        ra.addFlashAttribute("toastMsg", resultado.getMensaje());
        ra.addFlashAttribute("toastType", resultado.getTipo());
        return "redirect:/productos";
    }
}