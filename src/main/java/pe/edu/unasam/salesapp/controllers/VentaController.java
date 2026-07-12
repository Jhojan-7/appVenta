package pe.edu.unasam.salesapp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.*;
import pe.edu.unasam.salesapp.services.*;
import pe.edu.unasam.salesapp.repository.VentaRepository; // Inyectar

import java.util.List;
import java.util.Map;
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
    @Autowired private VentaRepository ventaRepository;

    @GetMapping
    public String mostrarModuloVentas(Model model) {
        Optional<TurnoCaja> turnoOpt = turnoCajaService.obtenerTurnoActivo();

        if (turnoOpt.isEmpty()) {
            return "redirect:/transacciones/control-caja?error=Debe+aperturar+caja+antes+de+vender";
        }

        if (!model.containsAttribute("venta")) {
            model.addAttribute("venta", new Venta());
        }

        TurnoCaja turnoActivo = turnoOpt.get();
        model.addAttribute("tiposComprobante", tipoComprobanteService.listarTodos());
        model.addAttribute("metodosPago", metodoPagoService.listarTodos());
        model.addAttribute("turnoActivo", turnoActivo);

        // Historial de ventas para la tabla inferior
        model.addAttribute("historialVentas", ventaRepository.findByTurnoCaja(turnoActivo));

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
        if (lista.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(lista.get(0));
    }

    // Endpoint para el Doble Clic (Genera el recibo de ventas pasadas)
    @GetMapping("/api/recibo/{idVenta}")
    @ResponseBody
    public ResponseEntity<?> obtenerRecibo(@PathVariable("idVenta") Integer idVenta) {

        // CORRECCIÓN: Usamos el método personalizado que hace el JOIN FETCH
        Optional<Venta> ventaOpt = ventaRepository.findByIdConDetalles(idVenta);

        if (ventaOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        String recibo = generarTextoRecibo(ventaOpt.get());
        return ResponseEntity.ok(Map.of("texto", recibo));
    }


    @PostMapping("/registrar")
    public String procesarYGuardarVenta(@ModelAttribute("venta") Venta venta,
                                        RedirectAttributes redirectAttributes) {
        try {
            if (venta.getCliente() != null && venta.getCliente().getIdCliente() == null) {
                venta.setCliente(null);
            }

            Venta guardada = ventaService.registrarVenta(venta);

            // 🔥 Recargar la venta con detalles y productos inicializados
            Venta ventaConDetalles = ventaRepository.findByIdConDetalles(guardada.getIdVenta())
                    .orElseThrow(() -> new RuntimeException("No se pudo cargar la venta recién creada"));

            String textoRecibo = generarTextoRecibo(ventaConDetalles);

            redirectAttributes.addFlashAttribute("mensajeExito",
                    "¡Venta procesada con éxito! ID: " + guardada.getIdVenta());
            redirectAttributes.addFlashAttribute("vueltoAEntregar", guardada.getVuelto());
            redirectAttributes.addFlashAttribute("reciboGenerado", textoRecibo);

            return "redirect:/ventas";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError",
                    "Error al procesar: " + e.getMessage());
            redirectAttributes.addFlashAttribute("venta", venta);
            return "redirect:/ventas";
        }
    }

    // Método utilitario para construir el ticket
    private String generarTextoRecibo(Venta v) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("          TICKET DE VENTA #").append(v.getIdVenta()).append("\n");
        sb.append("========================================\n");
        sb.append("Fecha: ").append(v.getFecha()).append("\n");
        if (v.getCliente() != null) {
            String nombre = v.getCliente().getRazonSocial() != null
                    ? v.getCliente().getRazonSocial()
                    : v.getCliente().getNombres() + " " + v.getCliente().getApellidoPaterno();
            sb.append("Cliente: ").append(nombre).append("\n");
            sb.append("Doc: ").append(v.getCliente().getNumeroDoc()).append("\n");
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-25s %-5s %s\n", "Producto", "Cant", "SubT"));
        sb.append("----------------------------------------\n");
        for (DetalleVenta d : v.getDetalles()) {
            String prodNombre = null;
            if (d.getProducto() != null) {
                prodNombre = d.getProducto().getNombreProducto();
            }
            // Si el nombre es null, asignar un valor por defecto
            if (prodNombre == null) prodNombre = "Producto sin nombre";
            // Truncar si es muy largo
            if (prodNombre.length() > 22) prodNombre = prodNombre.substring(0, 22) + "...";
            sb.append(String.format("%-25s %-5d S/.%.2f\n", prodNombre, d.getCantidad(), d.getSubtotal()));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-31s S/.%.2f\n", "OP. GRAVADA:", v.getSubTotal()));
        sb.append(String.format("%-31s S/.%.2f\n", "I.G.V. (18%):", v.getIgvTotal()));
        sb.append(String.format("%-31s S/.%.2f\n", "TOTAL A PAGAR:", v.getMontoTotal()));
        sb.append("========================================\n");
        sb.append(String.format("%-31s S/.%.2f\n", "PAGO RECIBIDO:", v.getMontoRecibido()));
        sb.append(String.format("%-31s S/.%.2f\n", "VUELTO:", v.getVuelto()));
        sb.append("========================================\n");
        sb.append("        ¡GRACIAS POR SU COMPRA!         \n");
        return sb.toString();
    }
}