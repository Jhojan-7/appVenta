package pe.edu.unasam.salesapp.controllers;

import pe.edu.unasam.salesapp.entities.MetodoPago;
import pe.edu.unasam.salesapp.services.MetodoPagoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/metodoPagos")
public class MetodoPagoController {

    @Autowired
    private MetodoPagoService service;

    @GetMapping
    public String index(Model model) {
        List<MetodoPago> lista = service.listarTodos();
        long totalVentas = lista.stream().mapToLong(MetodoPago::getCantidadVentas).sum();

        model.addAttribute("metodos", lista);
        model.addAttribute("totalMetodos", lista.size());
        model.addAttribute("totalVentas", totalVentas);
        return "metodoPagos";
    }

    @PostMapping("/guardar")
    @ResponseBody
    public ResponseEntity<?> guardar(@RequestBody MetodoPago metodoPago) {
        try {
            MetodoPago resultado = service.guardar(metodoPago);
            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al procesar el registro");
        }
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<MetodoPago> obtenerPorId(@PathVariable Integer id) {
        MetodoPago mp = service.buscarPorId(id);
        return (mp != null) ? ResponseEntity.ok(mp) : ResponseEntity.notFound().build();
    }
}