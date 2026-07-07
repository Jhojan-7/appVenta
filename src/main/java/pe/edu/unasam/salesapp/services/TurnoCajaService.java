package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.TurnoCaja;
import java.math.BigDecimal;
import java.util.Optional;

public interface TurnoCajaService {
    Optional<TurnoCaja> obtenerTurnoActivo();
    // Cambiados a BigDecimal:
    TurnoCaja aperturarTurno(Integer idCaja, BigDecimal montoInicial, Integer idColaborador);
    TurnoCaja cerrarTurno(BigDecimal montoFisico, String justificacion);
}