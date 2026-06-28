package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.entities.EstadoProducto;
import pe.edu.unasam.salesapp.repository.EstadoProductoRepository;
import pe.edu.unasam.salesapp.services.EstadoProductoService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EstadoProductoServiceImpl implements EstadoProductoService {

    private final EstadoProductoRepository estadoProductoRepository;

    @Override
    public List<EstadoProducto> listarTodos() {
        return estadoProductoRepository.findAll();
    }

    @Override
    public Optional<EstadoProducto> buscarPorId(Integer id) {
        return estadoProductoRepository.findById(id);
    }

    @Override
    public EstadoProducto guardar(EstadoProducto estadoProducto) {
        return estadoProductoRepository.save(estadoProducto);
    }

    @Override
    public void eliminar(Integer id) {
        estadoProductoRepository.deleteById(id);
    }

    @Override
    public List<EstadoProducto> buscarPorEstado(String estado) {
        return estadoProductoRepository.findByEstadoContainingIgnoreCase(estado);
    }
}