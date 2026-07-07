package pe.edu.unasam.salesapp.services;

import org.springframework.ui.Model;
import pe.edu.unasam.salesapp.entities.Estado;

import java.util.List;
import java.util.Optional;

public interface EstadoService {

    List<Estado> listarTodos();

    Optional<Estado> buscarPorId(Integer id);

    void poblarModelFormulario(Model model, Estado estado, Integer idEditando);

    ResultadoOperacion registrar(Integer idEstadoProducto, String estado);

    ResultadoOperacion actualizar(Integer id, String estado);
}