package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.salesapp.entities.MetodoPago;
import pe.edu.unasam.salesapp.repository.MetodoPagoRepository;
import pe.edu.unasam.salesapp.services.MetodoPagoService;

import java.util.ArrayList;
import java.util.List;

@Service
public class MetodoPagoServiceImpl implements MetodoPagoService {

    @Autowired
    private MetodoPagoRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<MetodoPago> listarTodos() {
        // Al quitar el return previo, ahora esta línea se ejecutará sin dar error
        List<Object[]> results = repository.findAllWithVentasCount();
        List<MetodoPago> lista = new ArrayList<>();

        for (Object[] result : results) {
            MetodoPago mp = new MetodoPago();
            mp.setIdMetodoPago((Integer) result[0]);
            mp.setDescripcion((String) result[1]);
            Number count = (Number) result[2];
            mp.setCantidadVentas(count != null ? count.longValue() : 0L);

            lista.add(mp);
        }
        return lista;
    }

    @Override
    public MetodoPago guardar(MetodoPago metodoPago) {
        return repository.save(metodoPago);
    }

    @Override
    public MetodoPago buscarPorId(Integer id) {
        return repository.findById(id).orElse(null);
    }
}