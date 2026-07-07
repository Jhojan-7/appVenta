package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.salesapp.entities.Producto;
import pe.edu.unasam.salesapp.repository.ProductoRepository;
import pe.edu.unasam.salesapp.services.ProductoService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;

    @Override
    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    @Override
    public Optional<Producto> buscarPorId(String id) {
        return productoRepository.findById(id);
    }

    @Override
    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }



    @Override
    @Transactional(readOnly = true)
    public List<Producto> buscarPorNombreOCodigo(String term) {
        // Ejecuta la consulta personalizada JPQL evitando errores por nombres largos de Hibernate
        return productoRepository.buscarPorCodigoONombre(term);
    }
}