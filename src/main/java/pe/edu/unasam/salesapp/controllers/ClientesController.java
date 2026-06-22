package pe.edu.unasam.salesapp.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.salesapp.entities.Clientes;
import pe.edu.unasam.salesapp.services.ClientesService;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*") // Permite temporalmente llamadas desde cualquier puerto (frontend)
public class ClientesController {

    @Autowired
    private ClientesService clientesService;

    @GetMapping
    public List<Clientes> listar() {
        return clientesService.listarTodos();
    }

    @PostMapping
    public ResponseEntity<Clientes> guardar(@RequestBody Clientes cliente) {
        Clientes nuevoCliente = clientesService.guardar(cliente);
        return new ResponseEntity<>(nuevoCliente, HttpStatus.CREATED);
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
        return java.util.Collections.emptyList();
    }
    @GetMapping("/estadisticas")
    public ResponseEntity<java.util.Map<String, Long>> obtenerEstadisticas() {
        return ResponseEntity.ok(clientesService.obtenerEstadisticas());
    }

    @GetMapping("/existe/{documento}")
    public ResponseEntity<Boolean> verificarExistencia(@PathVariable String documento) {
        return ResponseEntity.ok(clientesService.existeDocumento(documento));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Clientes> actualizar(@PathVariable Integer id, @RequestBody Clientes cliente) {
        Clientes clienteActualizado = clientesService.actualizar(id, cliente);
        return ResponseEntity.ok(clienteActualizado);
    }
}