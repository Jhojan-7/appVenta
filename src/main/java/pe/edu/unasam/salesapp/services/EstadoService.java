package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.Estado;

import java.util.List;
import java.util.Optional;

public interface EstadoService {
    List<Estado> listarTodos();
    Optional<Estado> buscarPorId(Integer id);
    Estado guardar(Estado estado);
}