package pe.edu.unasam.salesapp.services;
import pe.edu.unasam.salesapp.entities.EstadosAsignacion;
import java.util.List;
public interface EstadosAsignacionService {
    List<EstadosAsignacion> listarTodos();
    EstadosAsignacion buscarPorId(Integer id);
}
