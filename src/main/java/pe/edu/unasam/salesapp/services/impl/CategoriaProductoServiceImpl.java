package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.entities.CategoriaProducto;
import pe.edu.unasam.salesapp.repository.CategoriaProductoRepository;
import pe.edu.unasam.salesapp.services.CategoriaProductoService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoriaProductoServiceImpl implements CategoriaProductoService {

    private final CategoriaProductoRepository categoriaProductoRepository;

    @Override
    public List<CategoriaProducto> listarTodas() {
        return categoriaProductoRepository.findAll();
    }

    @Override
    public Optional<CategoriaProducto> buscarPorId(Integer id) {
        return categoriaProductoRepository.findById(id);
    }

    @Override
    public CategoriaProducto guardar(CategoriaProducto categoria) {
        return categoriaProductoRepository.save(categoria);
    }
}