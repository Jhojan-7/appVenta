package pe.edu.unasam.salesapp.controllers;

import pe.edu.unasam.salesapp.entities.TipoComprobante;
import pe.edu.unasam.salesapp.services.TipoComprobanteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/tipo-comprobantes") // <-- antes: "/tipoComprobantes" (no coincidía con el JS)
public class TipoComprobanteController {

    @Autowired
    private TipoComprobanteService service;

    @GetMapping
    public String index(Model model) {
        List<TipoComprobante> lista = service.listarTodos();
        long totalVentas = lista.stream().mapToLong(TipoComprobante::getCantidadVentas).sum();

        model.addAttribute("comprobantes", lista);
        model.addAttribute("totalTipos", lista.size());
        model.addAttribute("totalVentas", totalVentas);

        // Esto le dice a Thymeleaf que busque "tipoComprobantes.html"
        return "tipoComprobantes";
    }

    @PostMapping("/guardar")
    @ResponseBody
    public ResponseEntity<?> guardar(@RequestBody TipoComprobante tipoComprobante) {
        // Validación mínima de servidor (el "required" del HTML solo valida en el navegador)
        if (tipoComprobante.getDescripcion() == null || tipoComprobante.getDescripcion().isBlank()) {
            return ResponseEntity.badRequest().body("La descripción no puede estar vacía");
        }

        try {
            TipoComprobante resultado = service.guardar(tipoComprobante);
            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al procesar el registro: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<TipoComprobante> obtenerPorId(@PathVariable Integer id) {
        TipoComprobante tc = service.buscarPorId(id);
        return (tc != null) ? ResponseEntity.ok(tc) : ResponseEntity.notFound().build();
    }
}