package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.entities.CalidadProducto;
import pe.edu.unasam.salesapp.repository.CalidadProductoRepository;
import pe.edu.unasam.salesapp.services.CalidadProductoService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CalidadProductoServiceImpl implements CalidadProductoService {

    private final CalidadProductoRepository calidadProductoRepository;

    @Override
    public List<CalidadProducto> listarTodos() {
        return calidadProductoRepository.findAll();
    }

    @Override
    public Optional<CalidadProducto> buscarPorId(Integer id) {
        return calidadProductoRepository.findById(id);
    }

    @Override
    public CalidadProducto guardar(CalidadProducto calidadProducto) {
        return calidadProductoRepository.save(calidadProducto);
    }

    @Override
    public void eliminar(Integer id) {
        calidadProductoRepository.deleteById(id);
    }

    @Override
    public List<CalidadProducto> buscarPorDescripcion(String descripcion) {
        return calidadProductoRepository.findByDescripcionContainingIgnoreCase(descripcion);
    }
}