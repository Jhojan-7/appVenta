package pe.edu.unasam.salesapp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Producto;
import pe.edu.unasam.salesapp.entities.Venta;
import pe.edu.unasam.salesapp.services.ClientesService;
import pe.edu.unasam.salesapp.services.MetodoPagoService;
import pe.edu.unasam.salesapp.services.ProductoService;
import pe.edu.unasam.salesapp.services.TipoComprobanteService;
import pe.edu.unasam.salesapp.services.VentaService;

import java.util.List;

@Controller
@RequestMapping("/ventas")
public class VentaController {

    @Autowired private TipoComprobanteService tipoComprobanteService;
    @Autowired private MetodoPagoService metodoPagoService;
    @Autowired private ProductoService productoService;
    @Autowired private ClientesService clientesService;
    @Autowired private VentaService ventaService;

    @GetMapping
    public String mostrarModuloVentas(Model model) {
        if (!model.containsAttribute("venta")) {
            model.addAttribute("venta", new Venta());
        }
        model.addAttribute("tiposComprobante", tipoComprobanteService.listarTodos());
        model.addAttribute("metodosPago", metodoPagoService.listarTodos());
        return "ventas";
    }

    @GetMapping("/api/productos/buscar")
    @ResponseBody
    public List<Producto> buscarProductosAsync(@RequestParam("term") String term) {
        return productoService.buscarPorNombreOCodigo(term);
    }

    @GetMapping("/api/clientes/buscar/{doc}")
    @ResponseBody
    public ResponseEntity<?> buscarClienteAsync(@PathVariable("doc") String doc) {
        var lista = clientesService.buscarPorDocumento(doc);
        if (lista.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(lista.get(0));
    }

    @PostMapping("/registrar")
    public String procesarYGuardarVenta(@ModelAttribute("venta") Venta venta, RedirectAttributes redirectAttributes) {
        try {
            // LIMPIEZA DE DATOS: Prevenir errores de Hibernate si el cliente es anónimo
            if (venta.getCliente() != null && venta.getCliente().getIdCliente() == null) {
                venta.setCliente(null);
            }

            // Nota: Aquí debes asociar el TurnoCaja activo según la lógica de tu negocio.
            Venta guardada = ventaService.registrarVenta(venta);

            redirectAttributes.addFlashAttribute("mensajeExito", "¡Venta procesada con éxito! ID: " + guardada.getIdVenta());
            redirectAttributes.addFlashAttribute("vueltoAEntregar", guardada.getVuelto());
            return "redirect:/ventas";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "Error al procesar la transacción: " + e.getMessage());
            redirectAttributes.addFlashAttribute("venta", venta);
            return "redirect:/ventas";
        }
    }
}