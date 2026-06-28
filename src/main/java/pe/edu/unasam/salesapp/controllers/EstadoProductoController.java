package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.EstadoProducto;
import pe.edu.unasam.salesapp.repository.ProductoRepository;
import pe.edu.unasam.salesapp.services.EstadoProductoService;

import java.util.List;

@Controller
@RequestMapping("/estados-producto")
@RequiredArgsConstructor
public class EstadoProductoController {

    private final EstadoProductoService estadoProductoService;
    private final ProductoRepository productoRepository;


    /* ==========================================================
       Mostrar listado principal
       ========================================================== */
    @GetMapping
    public String listar(Model model) {

        poblarModel(model, new EstadoProducto(), null);

        return "estadoProducto";
    }


    /* ==========================================================
       Cargar estado para edición
       ========================================================== */
    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable Integer id,
                               Model model) {

        EstadoProducto estadoProducto = estadoProductoService
                .buscarPorId(id)
                .orElseGet(EstadoProducto::new);

        poblarModel(model, estadoProducto, id);

        return "estadoProducto";
    }


    /* ==========================================================
       Guardar nuevo estado
       ========================================================== */
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute EstadoProducto estadoProducto,
                          RedirectAttributes ra) {

        estadoProductoService.guardar(estadoProducto);

        mostrarToast(
                ra,
                "Estado registrado correctamente.",
                "success"
        );

        return "redirect:/estados-producto";
    }


    /* ==========================================================
       Modificar estado
       ========================================================== */
    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id,
                            @ModelAttribute EstadoProducto estadoProducto,
                            RedirectAttributes ra) {

        estadoProducto.setIdEstadoProducto(id);

        estadoProductoService.guardar(estadoProducto);

        mostrarToast(
                ra,
                "Estado actualizado correctamente.",
                "success"
        );

        return "redirect:/estados-producto";
    }


    /* ==========================================================
       Cancelar edición
       ========================================================== */
    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/estados-producto";
    }


    /* ==========================================================
       Cargar información del dashboard
       ========================================================== */
    private void poblarModel(Model model,
                             EstadoProducto estadoProducto,
                             Integer idEditando) {

        List<EstadoProducto> estados = estadoProductoService.listarTodos();

        model.addAttribute("estadoProducto", estadoProducto);
        model.addAttribute("idEditando", idEditando);
        model.addAttribute("estados", estados);

        cargarEstadisticas(model, estados);

    }


    /* ==========================================================
       Tarjetas estadísticas
       ========================================================== */
    private void cargarEstadisticas(Model model,
                                    List<EstadoProducto> estados) {

        long totalEstados = estados.size();

        long totalProductos = productoRepository.count();

        long estadosEnUso = estados.stream()
                .filter(estado ->
                        productoRepository.countByEstadoProducto_IdEstadoProducto(
                                estado.getIdEstadoProducto()) > 0)
                .count();

        model.addAttribute("totalEstados", totalEstados);
        model.addAttribute("estadosEnUso", estadosEnUso);
        model.addAttribute("sinUso", totalEstados - estadosEnUso);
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