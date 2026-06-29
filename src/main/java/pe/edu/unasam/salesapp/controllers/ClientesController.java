package pe.edu.unasam.salesapp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.salesapp.entities.Clientes;
import pe.edu.unasam.salesapp.services.ClientesService;
import java.util.Collections;
import java.util.List;
import java.util.Map;

// ── Vista MVC (sirve el HTML de Thymeleaf) ──────────────────────────────────
@Controller
@RequestMapping("/clientes")
class ClientesMvcController {
    @GetMapping
    public String vista() {
        return "clientes"; // → src/main/resources/templates/clientes.html
    }
}

// ── API REST (consumida por el JS del frontend) ──────────────────────────────
@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
public class ClientesController {

    @Autowired
    private ClientesService clientesService;

    @GetMapping
    public List<Clientes> listar() {
        return clientesService.listarTodos();
    }

    @PostMapping
    public ResponseEntity<Clientes> guardar(@RequestBody Clientes cliente) {
        Clientes nuevo = clientesService.guardar(cliente);
        return new ResponseEntity<>(nuevo, HttpStatus.CREATED);
    }

    @GetMapping("/buscar")
    public List<Clientes> buscar(
            @RequestParam(required = false) String documento,
            @RequestParam(required = false) String nombre) {
        if (documento != null && !documento.isEmpty()) {
            return clientesService.buscarPorDocumento(documento);
        } else if (nombre != null && !nombre.isEmpty()) {
            return clientesService.buscarPorNombre(nombre);
        }
        return Collections.emptyList();
    }

    @GetMapping("/estadisticas")
    public ResponseEntity<Map<String, Long>> obtenerEstadisticas() {
        return ResponseEntity.ok(clientesService.obtenerEstadisticas());
    }

    @GetMapping("/existe/{documento}")
    public ResponseEntity<Boolean> verificarExistencia(@PathVariable String documento) {
        return ResponseEntity.ok(clientesService.existeDocumento(documento));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Clientes> actualizar(@PathVariable Integer id, @RequestBody Clientes cliente) {
        return ResponseEntity.ok(clientesService.actualizar(id, cliente));
    }
}