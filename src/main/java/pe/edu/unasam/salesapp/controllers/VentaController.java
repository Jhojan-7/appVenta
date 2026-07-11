package pe.edu.unasam.salesapp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional; // <-- IMPORTANTE PARA EVITAR EL ERROR DEL DOBLE CLIC
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Producto;
import pe.edu.unasam.salesapp.entities.TurnoCaja;
import pe.edu.unasam.salesapp.entities.Venta;
import pe.edu.unasam.salesapp.services.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/ventas")
public class VentaController {

    @Autowired private TipoComprobanteService tipoComprobanteService;
    @Autowired private MetodoPagoService metodoPagoService;
    @Autowired private ProductoService productoService;
    @Autowired private ClientesService clientesService;
    @Autowired private VentaService ventaService;
    @Autowired private TurnoCajaService turnoCajaService;

    @GetMapping
    public String mostrarModuloVentas(Model model) {

        Optional<TurnoCaja> turnoOpt = turnoCajaService.obtenerTurnoActivo();

        if (turnoOpt.isEmpty()) {
            return "redirect:/transacciones/control-caja?error=Debe+aperturar+caja+antes+de+vender";
        }

        if (!model.containsAttribute("venta")) {
            model.addAttribute("venta", new Venta());
        }
        model.addAttribute("tiposComprobante", tipoComprobanteService.listarTodos());
        model.addAttribute("metodosPago", metodoPagoService.listarTodos());
        model.addAttribute("turnoActivo", turnoOpt.get());

        List<Venta> ventasDelTurno = ventaService.listarVentasPorTurno(turnoOpt.get().getIdTurnosCaja());
        model.addAttribute("ventasDelTurno", ventasDelTurno);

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
            if (venta.getCliente() != null && venta.getCliente().getIdCliente() == null) {
                venta.setCliente(null);
            }

            Venta guardada = ventaService.registrarVenta(venta);

            redirectAttributes.addFlashAttribute("mensajeExito", "¡Venta procesada con éxito! ID: " + guardada.getIdVenta());
            redirectAttributes.addFlashAttribute("vueltoAEntregar", guardada.getVuelto());

            // NUEVO: Enviamos el ID de la venta recién generada para que el JS lo atrape
            redirectAttributes.addFlashAttribute("idVentaGenerada", guardada.getIdVenta());

            return "redirect:/ventas";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "Error al procesar la transacción: " + e.getMessage());
            redirectAttributes.addFlashAttribute("venta", venta);
            return "redirect:/ventas";
        }
    }

    // NUEVO: Agregamos @Transactional para que lea los detalles sin explotar
    @GetMapping("/api/recibo/{idVenta}")
    @ResponseBody
    @Transactional(readOnly = true)
    public ResponseEntity<?> obtenerReciboVenta(@PathVariable("idVenta") Integer idVenta) {
        Optional<Venta> ventaOpt = ventaService.buscarPorId(idVenta);
        if (ventaOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Venta v = ventaOpt.get();

        java.util.Map<String, Object> recibo = new java.util.HashMap<>();
        recibo.put("idVenta", v.getIdVenta());
        recibo.put("fecha", v.getFecha().toString());
        recibo.put("cliente", v.getCliente() != null ? v.getCliente().getNombreCompleto() : "Cliente Genérico (Anónimo)");
        recibo.put("documentoCliente", v.getCliente() != null ? v.getCliente().getNumeroDoc() : "00000000");
        recibo.put("subTotal", v.getSubTotal());
        recibo.put("igvTotal", v.getIgvTotal());
        recibo.put("montoTotal", v.getMontoTotal());
        recibo.put("montoRecibido", v.getMontoRecibido());
        recibo.put("vuelto", v.getVuelto());
        recibo.put("tipoComprobante", v.getTipoComprobante().getNombre());
        recibo.put("metodoPago", v.getMetodoPago().getNombre());

        java.util.List<java.util.Map<String, Object>> detalles = v.getDetalles().stream().map(d -> {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("cantidad", d.getCantidad());
            map.put("producto", d.getProducto().getNombreProducto());
            map.put("precioUnitario", d.getPrecioUnitario());
            map.put("subtotal", d.getSubtotal());
            return map;
        }).toList();

        recibo.put("detalles", detalles);

        return ResponseEntity.ok(recibo);
    }
}