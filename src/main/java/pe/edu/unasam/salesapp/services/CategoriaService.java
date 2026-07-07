package pe.edu.unasam.salesapp.services;

import org.springframework.ui.Model;
import pe.edu.unasam.salesapp.entities.Categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaService {

    List<Categoria> listarTodas();

    Optional<Categoria> buscarPorId(Integer id);

    void poblarModelFormulario(Model model, Categoria categoria, Integer idEditando);

    ResultadoOperacion registrar(Categoria categoria);

    ResultadoOperacion actualizar(Integer id, Categoria categoria);
}