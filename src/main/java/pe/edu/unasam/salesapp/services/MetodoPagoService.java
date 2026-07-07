package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.MetodoPago;
import java.util.List;

public interface MetodoPagoService {
    List<MetodoPago> listarTodos();
    MetodoPago guardar(MetodoPago metodoPago);
    MetodoPago buscarPorId(Integer id);
}