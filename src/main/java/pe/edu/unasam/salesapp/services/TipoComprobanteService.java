package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.TipoComprobante;
import java.util.List;

public interface TipoComprobanteService {
    List<TipoComprobante> listarTodos();
    TipoComprobante guardar(TipoComprobante tipoComprobante);
    TipoComprobante buscarPorId(Integer id);
}