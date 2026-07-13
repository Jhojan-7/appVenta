package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.entities.Compra;
import pe.edu.unasam.salesapp.repository.CompraRepository;
import pe.edu.unasam.salesapp.services.CompraService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompraServiceImpl implements CompraService {

    private final CompraRepository compraRepository;

    @Override
    public List<Compra> listarTodas() {
        return compraRepository.findAll();
    }

    @Override
    public Optional<Compra> buscarPorId(Integer id) {
        return compraRepository.findById(id);
    }

    @Override
    public Compra guardar(Compra compra) {
        return compraRepository.save(compra);
    }

    @Override
    public void eliminar(Integer id) {
        compraRepository.deleteById(id);
    }

    @Override
    public Double sumarMontoTotal() {
        return compraRepository.sumMontoTotal();
    }

    @Override
    public Double sumarIgv() {
        return compraRepository.sumIgv();
    }

    /** @Override
    public Long contarProveedores() {
        return compraRepository.countProveedoresDistintos();
    }*/
}