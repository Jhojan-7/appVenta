package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.EstadoProducto;

import java.util.List;
import java.util.Optional;

public interface EstadoProductoService {
    List<EstadoProducto> listarTodos();
    Optional<EstadoProducto> buscarPorId(Integer id);
    EstadoProducto guardar(EstadoProducto estadoProducto);
    void eliminar(Integer id);
    List<EstadoProducto> buscarPorEstado(String estado);
}