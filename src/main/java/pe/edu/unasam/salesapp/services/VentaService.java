package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.Venta;
import java.util.List;

public interface VentaService {
    Venta registrarVenta(Venta venta);
    List<Venta> listarVentas();
}