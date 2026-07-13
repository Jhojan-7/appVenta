package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.entities.Calidad;
import pe.edu.unasam.salesapp.repository.CalidadRepository;
import pe.edu.unasam.salesapp.services.CalidadService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CalidadServiceImpl implements CalidadService {

    private final CalidadRepository calidadRepository;

    @Override
    public List<Calidad> listarTodas() {
        return calidadRepository.findAll();
    }

    @Override
    public Optional<Calidad> buscarPorId(Integer id) {
        return calidadRepository.findById(id);
    }

    @Override
    public Calidad guardar(Calidad calidad) {
        return calidadRepository.save(calidad);
    }

    @Override
    public List<Calidad> buscarPorDescripcion(String descripcion) {
        return calidadRepository.findByDescripcionContainingIgnoreCase(descripcion);
    }
}