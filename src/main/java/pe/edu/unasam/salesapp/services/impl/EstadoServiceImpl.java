package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.entities.Estado;
import pe.edu.unasam.salesapp.repository.EstadoRepository;
import pe.edu.unasam.salesapp.services.EstadoService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EstadoServiceImpl implements EstadoService {

    private final EstadoRepository estadoRepository;

    @Override
    public List<Estado> listarTodos() {
        return estadoRepository.findAll();
    }

    @Override
    public Optional<Estado> buscarPorId(Integer id) {
        return estadoRepository.findById(id);
    }

    @Override
    public Estado guardar(Estado estado) {
        return estadoRepository.save(estado);
    }
}