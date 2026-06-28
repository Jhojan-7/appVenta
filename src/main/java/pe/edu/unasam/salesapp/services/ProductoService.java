package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.Producto;

import java.util.List;
import java.util.Optional;

public interface ProductoService {
    List<Producto> listarTodos();
    Optional<Producto> buscarPorId(String id);
    Producto guardar(Producto producto);
    void eliminar(String id);
    List<Producto> buscarPorNombre(String nombre);
}