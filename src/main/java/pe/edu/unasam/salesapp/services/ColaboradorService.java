package pe.edu.unasam.salesapp.services;
import pe.edu.unasam.salesapp.entities.Colaborador;
import java.util.List;
public interface ColaboradorService {
    List<Colaborador> listarTodos();
    Colaborador buscarPorId(Integer id);
    Colaborador guardar(Colaborador colaborador);
    List<Colaborador> buscarPorDni(String dni);
    List<Colaborador> buscarPorApellido(String apellido);
}
