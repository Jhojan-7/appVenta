package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.CalidadProducto;

import java.util.List;
import java.util.Optional;

public interface CalidadProductoService {
    List<CalidadProducto> listarTodos();
    Optional<CalidadProducto> buscarPorId(Integer id);
    CalidadProducto guardar(CalidadProducto calidadProducto);
    void eliminar(Integer id);
    List<CalidadProducto> buscarPorDescripcion(String descripcion);
}