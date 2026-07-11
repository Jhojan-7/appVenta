package pe.edu.unasam.salesapp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.salesapp.entities.Clientes;
import pe.edu.unasam.salesapp.services.ClientesService;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/clientes")
public class ClientesController {

    @Autowired
    private ClientesService clientesService;

    @GetMapping
    public String listarYFormulario(
            @RequestParam(required = false) String criterio,
            @RequestParam(required = false) Integer editId,
            @RequestParam(required = false) Boolean retornarVentas,
            @RequestParam(required = false) String doc,
            Model model) {

        // 1. CONTROL DE ESTADÍSTICAS SEGURO
        Map<String, Long> stats = new HashMap<>();
        try {
            Map<String, Long> reales = clientesService.obtenerEstadisticas();
            if (reales != null) {
                stats.put("total", reales.getOrDefault("total", 0L));
                stats.put("naturales", reales.getOrDefault("naturales", 0L));
                stats.put("empresas", reales.getOrDefault("empresas", 0L));
            }
        } catch (Exception e) {
            // Si falla la base de datos en las stats, ponemos 0 para que no bote Error 500
            stats.put("total", 0L);
            stats.put("naturales", 0L);
            stats.put("empresas", 0L);
        }
        model.addAttribute("stats", stats);

        // 2. BÚSQUEDA SEGURA
        List<Clientes> listaClientes = Collections.emptyList();
        if (criterio != null && !criterio.trim().isEmpty()) {
            try {
                listaClientes = clientesService.buscarPorNombre(criterio.trim());
            } catch (Exception e) {
                model.addAttribute("mensajeError", "Error en la búsqueda: " + e.getMessage());
            }
        }
        model.addAttribute("clientes", listaClientes);
        model.addAttribute("criterioBuscado", criterio);

        // 3. CONTROL DEL FORMULARIO
        model.addAttribute("documentoValidado",
                model.containsAttribute("documentoValidado")
                        ? model.getAttribute("documentoValidado")
                        : false);

        if (editId != null) {
            try {
                Clientes clienteEditar = clientesService.buscarPorId(editId).orElse(new Clientes());
                model.addAttribute("clienteForm", clienteEditar);
                model.addAttribute("modoEdicion", true);
            } catch (Exception e) {
                model.addAttribute("mensajeError", "No se pudo cargar el cliente a editar.");
                model.addAttribute("clienteForm", new Clientes());
                model.addAttribute("modoEdicion", false);
            }
        } else {
            if (!model.containsAttribute("clienteForm")) {
                Clientes nuevoCliente = new Clientes();

                // Si la URL trae el documento desde ventas, lo auto-completamos
                if (doc != null && !doc.trim().isEmpty()) {
                    nuevoCliente.setNumeroDoc(doc.trim());
                }

                model.addAttribute("clienteForm", nuevoCliente);
            }
            if (!model.containsAttribute("modoEdicion")) {
                model.addAttribute("modoEdicion", false);
            }
        }

        // Pasamos la variable al HTML para encender el aviso azul
        model.addAttribute("retornarVentas", retornarVentas != null && retornarVentas);

        return "clientes";
    }

    @PostMapping("/validar")
    public String validarDocumento(
            @ModelAttribute("clienteForm") Clientes cliente,
            @RequestParam(required = false) Boolean retornarVentas,
            RedirectAttributes redirectAttributes) {

        String doc = (cliente.getNumeroDoc() != null) ? cliente.getNumeroDoc().trim() : "";

        if (doc.length() != 8 && doc.length() != 11) {
            redirectAttributes.addFlashAttribute("mensajeError", "Documento inválido. Debe tener 8 dígitos (DNI) o 11 (RUC).");
            redirectAttributes.addFlashAttribute("clienteForm", cliente);
            if (retornarVentas != null && retornarVentas) redirectAttributes.addAttribute("retornarVentas", true);
            return "redirect:/clientes";
        }

        if (doc.length() == 11 && !doc.startsWith("10") && !doc.startsWith("20")) {
            redirectAttributes.addFlashAttribute("mensajeError", "RUC inválido. Debe iniciar con 10 o 20.");
            redirectAttributes.addFlashAttribute("clienteForm", cliente);
            if (retornarVentas != null && retornarVentas) redirectAttributes.addAttribute("retornarVentas", true);
            return "redirect:/clientes";
        }

        try {
            if (clientesService.existeDocumento(doc)) {
                redirectAttributes.addFlashAttribute("mensajeError", "El documento " + doc + " ya se encuentra registrado.");
                cliente.setNumeroDoc("");
                redirectAttributes.addFlashAttribute("clienteForm", cliente);
            } else {
                redirectAttributes.addFlashAttribute("mensajeExito", "¡Documento disponible! Proceda a llenar los datos.");
                redirectAttributes.addFlashAttribute("clienteForm", cliente);
                redirectAttributes.addFlashAttribute("documentoValidado", true);
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "Error al validar: " + e.getMessage());
            redirectAttributes.addFlashAttribute("clienteForm", cliente);
        }

        // Preserva el estado en la URL de redirección si estamos en flujo de ventas
        if (retornarVentas != null && retornarVentas) {
            redirectAttributes.addAttribute("retornarVentas", true);
        }

        return "redirect:/clientes";
    }

    @PostMapping("/guardar")
    public String guardarOActualizar(
            @ModelAttribute("clienteForm") Clientes cliente,
            @RequestParam(required = false) Boolean modoEdicion,
            @RequestParam(required = false) Boolean retornarVentas,
            RedirectAttributes redirectAttributes) {

        try {
            if (modoEdicion != null && modoEdicion && cliente.getIdCliente() != null) {
                clientesService.actualizar(cliente.getIdCliente(), cliente);
                redirectAttributes.addFlashAttribute("mensajeExito", "Cliente actualizado correctamente.");
            } else {
                clientesService.guardar(cliente);

                // --- REDIRECCIÓN MÁGICA A VENTAS ---
                if (retornarVentas != null && retornarVentas) {
                    redirectAttributes.addFlashAttribute("mensajeExito", "Cliente registrado exitosamente. Continúe con su venta.");
                    return "redirect:/ventas";
                } else {
                    redirectAttributes.addFlashAttribute("mensajeExito", "Cliente registrado correctamente.");
                }
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "Error al guardar: " + e.getMessage());
            redirectAttributes.addFlashAttribute("clienteForm", cliente);

            // Mantener el flag en caso de error de guardado
            if (retornarVentas != null && retornarVentas) {
                redirectAttributes.addAttribute("retornarVentas", true);
            }
        }
        return "redirect:/clientes";
    }
}