package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.Calidad;
import java.util.List;
import java.util.Optional;

public interface CalidadService {

    List<Calidad> listarTodas();

    Optional<Calidad> buscarPorId(Integer id);

    Calidad guardar(Calidad calidad);

    List<Calidad> buscarPorDescripcion(String descripcion);
}