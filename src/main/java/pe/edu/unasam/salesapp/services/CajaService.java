package pe.edu.unasam.salesapp.services;

import pe.edu.unasam.salesapp.entities.Caja;
import java.util.List;

public interface CajaService {
    List<Caja> listarCajasDisponibles();
}