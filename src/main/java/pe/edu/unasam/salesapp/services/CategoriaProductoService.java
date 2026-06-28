package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.CategoriaProducto;

import java.util.List;
import java.util.Optional;

public interface CategoriaProductoService {

    List<CategoriaProducto> listarTodas();

    Optional<CategoriaProducto> buscarPorId(Integer id);

    CategoriaProducto guardar(CategoriaProducto categoria);
}