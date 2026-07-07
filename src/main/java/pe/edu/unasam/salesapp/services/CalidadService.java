package pe.edu.unasam.salesapp.services;

import org.springframework.ui.Model;
import pe.edu.unasam.salesapp.entities.Calidad;

import java.util.List;
import java.util.Optional;

public interface CalidadService {
    List<Calidad> listarTodas();
    Optional<Calidad> buscarPorId(Integer id);
    List<Calidad> buscarPorDescripcion(String descripcion);
    void poblarModelFormulario(Model model, Calidad calidad, Integer idEditando);
    ResultadoOperacion registrar(Calidad calidad);
    ResultadoOperacion actualizar(Integer id, Calidad calidad);
}