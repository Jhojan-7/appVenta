package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.Categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaService {
    List<Categoria> listarTodas();
    Optional<Categoria> buscarPorId(Integer id);
    Categoria guardar(Categoria categoria);
}