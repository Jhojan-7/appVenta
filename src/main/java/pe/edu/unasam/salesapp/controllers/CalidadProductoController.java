package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.CalidadProducto;
import pe.edu.unasam.salesapp.repository.ProductoRepository;
import pe.edu.unasam.salesapp.services.CalidadProductoService;

import java.util.List;

@Controller
@RequestMapping("/calidades-producto")
@RequiredArgsConstructor
public class CalidadProductoController {

    private final CalidadProductoService calidadProductoService;
    private final ProductoRepository productoRepository;

    /* ==========================================================
       Mostrar listado principal
       ========================================================== */
    @GetMapping
    public String listar(Model model) {
        poblarModel(model, new CalidadProducto(), null);
        return "calidadProducto";
    }

    /* ==========================================================
       Cargar calidad para edición
       ========================================================== */
    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable Integer id, Model model) {

        CalidadProducto calidadProducto = calidadProductoService
                .buscarPorId(id)
                .orElseGet(CalidadProducto::new);

        poblarModel(model, calidadProducto, id);

        return "calidadProducto";
    }

    /* ==========================================================
       Guardar nueva calidad
       ========================================================== */
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute CalidadProducto calidadProducto,
                          RedirectAttributes ra) {

        calidadProductoService.guardar(calidadProducto);

        mostrarToast(
                ra,
                "Calidad de producto registrada correctamente.",
                "success"
        );

        return "redirect:/calidades-producto";
    }

    /* ==========================================================
       Modificar calidad
       ========================================================== */
    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id,
                            @ModelAttribute CalidadProducto calidadProducto,
                            RedirectAttributes ra) {

        calidadProducto.setIdCalidadProducto(id);

        calidadProductoService.guardar(calidadProducto);

        mostrarToast(
                ra,
                "Calidad de producto actualizada correctamente.",
                "success"
        );

        return "redirect:/calidades-producto";
    }

    /* ==========================================================
       Cancelar edición
       ========================================================== */
    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/calidades-producto";
    }

    /* ==========================================================
       Cargar información del dashboard
       ========================================================== */
    private void poblarModel(Model model,
                             CalidadProducto calidadProducto,
                             Integer idEditando) {

        List<CalidadProducto> calidades = calidadProductoService.listarTodos();

        model.addAttribute("calidadProducto", calidadProducto);
        model.addAttribute("idEditando", idEditando);
        model.addAttribute("calidades", calidades);

        cargarEstadisticas(model, calidades);
    }

    /* ==========================================================
       Tarjetas estadísticas para el Dashboard
       ========================================================== */
    private void cargarEstadisticas(Model model,
                                    List<CalidadProducto> calidades) {

        long totalCalidades = calidades.size();
        long totalProductos = productoRepository.count();

        // Cuenta cuántas calidades están asignadas al menos a un producto
        long calidadesEnUso = calidades.stream()
                .filter(calidad ->
                        productoRepository.countByCalidadProducto_IdCalidadProducto(
                                calidad.getIdCalidadProducto()) > 0)
                .count();

        model.addAttribute("totalCalidades", totalCalidades);
        model.addAttribute("calidadesEnUso", calidadesEnUso);
        model.addAttribute("sinUso", totalCalidades - calidadesEnUso);
        model.addAttribute("totalProductos", totalProductos);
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