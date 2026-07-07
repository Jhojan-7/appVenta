package pe.edu.unasam.salesapp.services;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.ui.Model;
import pe.edu.unasam.salesapp.entities.Producto;

import java.util.List;
import java.util.Optional;

public interface ProductoService {
    List<Producto> listarTodos();
    Optional<Producto> buscarPorId(String id);

    Producto guardar(Producto producto);

    List<Producto> buscarPorNombreOCodigo(String term);


    void poblarModelFormulario(Model model, Producto producto, String idEditando);
    ResultadoOperacion registrar(Producto producto);
    ResultadoOperacion actualizar(String id, Producto producto);
}