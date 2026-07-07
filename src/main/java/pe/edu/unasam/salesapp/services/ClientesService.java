package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.Clientes;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ClientesService {
    List<Clientes> listarTodos();
    Optional<Clientes> buscarPorId(Integer id);
    Clientes guardar(Clientes cliente);
    Clientes actualizar(Integer id, Clientes cliente);
    void eliminar(Integer id);
    List<Clientes> buscarPorDocumento(String documento);
    List<Clientes> buscarPorNombre(String nombre);
    Map<String, Long> obtenerEstadisticas();
    boolean existeDocumento(String documento);
}