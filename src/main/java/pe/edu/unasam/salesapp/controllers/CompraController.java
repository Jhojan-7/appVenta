package pe.edu.unasam.salesapp.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Compra;
import pe.edu.unasam.salesapp.entities.DetalleCompra;
import pe.edu.unasam.salesapp.repository.ProductoRepository;
// import pe.edu.unasam.salesapp.repository.ProveedorRepository; // pendiente compañero
import pe.edu.unasam.salesapp.services.CompraService;
import pe.edu.unasam.salesapp.services.DetalleCompraService;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/compras")
public class CompraController {

    private final CompraService compraService;
    private final DetalleCompraService detalleCompraService;
    private final ProductoRepository productoRepository;
    // private final ProveedorRepository proveedorRepository; // pendiente compañero


    @GetMapping
    public String listar(Model model) {
        poblarModel(model, new Compra(), null);
        return "compras";
    }

    @GetMapping("/editar/{id}")
    public String cargarEditar(@PathVariable Integer id, Model model) {
        Compra compra = compraService.buscarPorId(id).orElseGet(Compra::new);
        poblarModel(model, compra, id);
        return "compras";
    }

    @GetMapping("/cancelar")
    public String cancelar() {
        return "redirect:/compras";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Compra compra, RedirectAttributes ra) {
        if (compra.getFecha() == null || compra.getMontoTotal() == null) {
            mostrarToast(ra, "Complete los campos obligatorios", "error");
            return "redirect:/compras";
        }
        compraService.guardar(compra);
        mostrarToast(ra, "Compra registrada correctamente", "success");
        return "redirect:/compras";
    }

    @PostMapping("/modificar/{id}")
    public String modificar(@PathVariable Integer id,
                            @ModelAttribute Compra compra,
                            RedirectAttributes ra) {
        compra.setIdCompra(id);
        compraService.guardar(compra);
        mostrarToast(ra, "Compra actualizada correctamente", "success");
        return "redirect:/compras";
    }

    @PostMapping("/detalle/guardar")
    public String guardarDetalle(@ModelAttribute DetalleCompra detalle,
                                 @RequestParam Integer fkIdCompra,
                                 RedirectAttributes ra) {
        detalle.setCompra(compraService.buscarPorId(fkIdCompra).orElseThrow());
        detalleCompraService.guardar(detalle);
        mostrarToast(ra, "Producto agregado al detalle", "success");
        return "redirect:/compras/editar/" + fkIdCompra;
    }


    /* ── helpers ── */

    private void poblarModel(Model model, Compra compra, Integer idEditando) {
        List<Compra> compras = compraService.listarTodas();

        model.addAttribute("compra", compra);
        model.addAttribute("idEditando", idEditando);
        model.addAttribute("compras", compras);
        model.addAttribute("detalleCompra", new DetalleCompra());

        // model.addAttribute("proveedores", proveedorRepository.findAll()); // pendiente compañero
        model.addAttribute("proveedores", List.of()); // lista vacía hasta que esté Proveedor

        model.addAttribute("productos", productoRepository.findAll());

        // Estadísticas
        model.addAttribute("totalCompras",        compras.size());
        model.addAttribute("montoTotalGeneral",   compraService.sumarMontoTotal());
        model.addAttribute("igvTotalGeneral",     compraService.sumarIgv());
        /** model.addAttribute("cantidadProveedores", compraService.contarProveedores());*/
    }

    private void mostrarToast(RedirectAttributes ra, String msg, String tipo) {
        ra.addFlashAttribute("toastMsg", msg);
        ra.addFlashAttribute("toastType", tipo);
    }
}