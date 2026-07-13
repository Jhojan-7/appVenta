package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.salesapp.entities.DetalleCompra;
import pe.edu.unasam.salesapp.repository.DetalleCompraRepository;
import pe.edu.unasam.salesapp.services.DetalleCompraService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DetalleCompraServiceImpl implements DetalleCompraService {

    private final DetalleCompraRepository detalleCompraRepository;

    @Override
    public List<DetalleCompra> listarTodos() {
        return detalleCompraRepository.findAll();
    }

    @Override
    public List<DetalleCompra> listarPorCompra(Integer idCompra) {
        return detalleCompraRepository.findByCompra_IdCompra(idCompra);
    }

    @Override
    public Optional<DetalleCompra> buscarPorId(Integer id) {
        return detalleCompraRepository.findById(id);
    }

    @Override
    @Transactional
    public DetalleCompra guardar(DetalleCompra detalle) {
        return detalleCompraRepository.save(detalle);
    }

    @Override
    @Transactional
    public List<DetalleCompra> guardarTodos(List<DetalleCompra> detalles) {
        return detalleCompraRepository.saveAll(detalles);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        detalleCompraRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void eliminarPorCompra(Integer idCompra) {
        detalleCompraRepository.deleteByCompra_IdCompra(idCompra);
    }
}