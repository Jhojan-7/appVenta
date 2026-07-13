package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.MovimientoCaja;
import java.util.List;

public interface MovimientoCajaService {
    List<MovimientoCaja> listarMovimientosPorTurno(Integer idTurno);
    void registrarMovimiento(MovimientoCaja movimiento);
}