package pe.edu.unasam.salesapp.services;
import pe.edu.unasam.salesapp.entities.Cargos;
import java.util.List;
public interface CargosService {
    List<Cargos> listarTodos();
    Cargos buscarPorId(Integer id);
    Cargos guardar(Cargos cargos);
    Cargos eliminar(Integer id);
}
