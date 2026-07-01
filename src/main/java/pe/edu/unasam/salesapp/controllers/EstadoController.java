package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Estado;
import pe.edu.unasam.salesapp.repository.ProductoRepository;
import pe.edu.unasam.salesapp.services.EstadoService;
import java.util.Map;
import java.util.stream.Collectors;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/estados")
public class EstadoController {
    private final EstadoService estadoService;
    private final ProductoRepository productoRepository;
    @GetMapping
    public String listar(Model model) {
        poblarModel(model, new Estado(), null);
        return "EstadoProducto";
    }
    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable Integer id, Model model) {
        Estado estado = estadoService.buscarPorId(id).orElseGet(Estado::new);
        poblarModel(model, estado, id);
        return "EstadoProducto";
    }
    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/estados";
    }
    @PostMapping("/guardar")
    public String guardar(@RequestParam(required = false) Integer idEstadoProducto,
                          @RequestParam String estado,
                          RedirectAttributes ra) {
        if (estado == null || estado.isBlank()) {
            mostrarToast(ra, "El estado no puede estar vacío", "error");
            return "redirect:/estados";
        }
        Estado e = new Estado();
        if (idEstadoProducto != null) e.setIdEstadoProducto(idEstadoProducto);
        e.setEstado(estado);
        estadoService.guardar(e);
        mostrarToast(ra, "Estado guardado correctamente", "success");
        return "redirect:/estados";
    }

    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id,
                            @RequestParam String estado,
                            RedirectAttributes ra) {
        Estado e = new Estado();
        e.setIdEstadoProducto(id);
        e.setEstado(estado);
        estadoService.guardar(e);
        mostrarToast(ra, "Estado actualizado correctamente", "success");
        return "redirect:/estados";
    }
    /* ── helpers ── */
    private void poblarModel(Model model, Estado estado, Integer idEditando) {
        List<Estado> estados = estadoService.listarTodos();

        // Contar productos por estado
        Map<Integer, Long> conteoPorEstado = productoRepository.contarPorEstado()
                .stream()
                .collect(Collectors.toMap(
                        r -> (Integer) r[0],
                        r -> (Long) r[1]
                ));

        estados.forEach(e -> e.setTotalProductos(
                conteoPorEstado.getOrDefault(e.getIdEstadoProducto(), 0L)
        ));

        model.addAttribute("estado_producto", estado);
        model.addAttribute("id_editando", idEditando);
        model.addAttribute("estados", estados);
        model.addAttribute("total_estados", estados.size());
        model.addAttribute("con_productos", conteoPorEstado.values().stream().mapToLong(Long::longValue).sum());
    }
    private void mostrarToast(RedirectAttributes ra, String msg, String tipo) {
        ra.addFlashAttribute("toast_msg", msg);
        ra.addFlashAttribute("toast_type", tipo);
    }
}