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

        // usar el método con JOIN FETCH
        model.addAttribute("historialVentas", ventaRepository.findByTurnoCajaWithDetails(turnoActivo));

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

        // ========== ENCABEZADO ==========
        sb.append("══════════════════════════════════════════\n");
        sb.append("     MULTISERVICIOS NOVEDADES CRISTIAN    \n");
        sb.append("   Av. Fitzcarrald 320, Huaraz - Ancash   \n");
        sb.append("          RUC: 10443563739                \n");
        sb.append("══════════════════════════════════════════\n");
        sb.append("\n");

        // ========== TIPO DE COMPROBANTE Y NÚMERO ==========
        String tipoComprobante = "BOLETA";
        String serie = "B001";
        if (v.getTipoComprobante() != null) {
            String nombre = v.getTipoComprobante().getNombre();
            if (nombre != null && nombre.toUpperCase().contains("FACTURA")) {
                tipoComprobante = "FACTURA";
                serie = "F001";
            } else {
                tipoComprobante = "BOLETA";
                serie = "B001";
            }
        }
        sb.append(tipoComprobante).append(" N°: ").append(serie).append("-");
        sb.append(String.format("%08d", v.getIdVenta())).append("\n");
        sb.append("Fecha: ").append(v.getFecha()).append("\n");
        sb.append("\n");

        // ========== CLIENTE ==========
        if (v.getCliente() != null) {
            sb.append("Cliente: ").append(v.getCliente().getNombreCompleto()).append("\n");
            sb.append("Documento: ").append(v.getCliente().getNumeroDoc()).append("\n");
            // Dirección del cliente
            String direccion = v.getCliente().getDireccion();
            if (direccion != null && !direccion.trim().isEmpty()) {
                sb.append("Dirección: ").append(direccion).append("\n");
            }
        } else {
            sb.append("Cliente: No especificado\n");
        }
        sb.append("\n");

        // ========== DETALLE DE PRODUCTOS ==========
        sb.append("─".repeat(40)).append("\n");
        sb.append(String.format("%-22s %-6s %s\n", "Producto", "Cant", "Total"));
        sb.append("─".repeat(40)).append("\n");

        for (DetalleVenta d : v.getDetalles()) {
            String prodNombre = d.getProducto() != null ? d.getProducto().getNombreProducto() : "Producto sin nombre";
            if (prodNombre.length() > 20) prodNombre = prodNombre.substring(0, 20) + "...";
            sb.append(String.format("%-22s %-6d S/.%.2f\n", prodNombre, d.getCantidad(), d.getSubtotal()));
        }

        sb.append("─".repeat(40)).append("\n");
        sb.append(String.format("%-30s S/.%.2f\n", "OP. GRAVADA:", v.getSubTotal()));
        sb.append(String.format("%-30s S/.%.2f\n", "I.G.V. (18%):", v.getIgvTotal()));
        sb.append("\n");
        sb.append(String.format("%-30s S/.%.2f\n", "TOTAL A PAGAR:", v.getMontoTotal()));
        sb.append("═".repeat(40)).append("\n");
        sb.append(String.format("%-30s S/.%.2f\n", "PAGO RECIBIDO:", v.getMontoRecibido()));
        sb.append(String.format("%-30s S/.%.2f\n", "VUELTO:", v.getVuelto()));
        sb.append("═".repeat(40)).append("\n");

        // ========== PIE DE PÁGINA ==========
        sb.append("\n");
        sb.append("  ¡GRACIAS POR SU COMPRA!  \n");
        sb.append("  Vuelva pronto           \n");
        sb.append("\n");
        sb.append("──────────────────────────────────────────\n");
        sb.append("  *Reclamos y devoluciones hasta\n");
        sb.append("   5 días después de la compra.\n");
        sb.append("──────────────────────────────────────────\n");

        return sb.toString();
    }
}