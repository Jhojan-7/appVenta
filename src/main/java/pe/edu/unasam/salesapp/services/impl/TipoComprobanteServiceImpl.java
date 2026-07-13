package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.salesapp.entities.TipoComprobante;
import pe.edu.unasam.salesapp.repository.TipoComprobanteRepository;
import pe.edu.unasam.salesapp.services.TipoComprobanteService;

import java.util.ArrayList;
import java.util.List;

@Service
public class TipoComprobanteServiceImpl implements TipoComprobanteService {

    @Autowired
    private TipoComprobanteRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<TipoComprobante> listarTodos() {
        // Se eliminó el return prematuro. Ahora la consulta se ejecuta sin error.
        List<Object[]> results = repository.findAllWithVentasCount();
        List<TipoComprobante> lista = new ArrayList<>();

        for (Object[] result : results) {
            TipoComprobante tc = new TipoComprobante();

            // Mapeamos columna por columna: id_tipo_comprobante, descripcion, COUNT(v.id_venta)
            tc.setIdTipoComprobante((Integer) result[0]);
            tc.setNombre((String) result[1]);

            Number count = (Number) result[2];
            tc.setCantidadVentas(count != null ? count.longValue() : 0L);

            lista.add(tc);
        }
        return lista;
    }

    @Override
    public TipoComprobante guardar(TipoComprobante tipoComprobante) {
        return repository.save(tipoComprobante);
    }

    @Override
    public TipoComprobante buscarPorId(Integer id) {
        return repository.findById(id).orElse(null);
    }
}