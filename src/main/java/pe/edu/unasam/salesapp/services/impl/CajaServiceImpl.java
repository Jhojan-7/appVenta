package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.entities.Caja;
import pe.edu.unasam.salesapp.repository.CajaRepository;
import pe.edu.unasam.salesapp.services.CajaService;
import java.util.List;

@Service
public class CajaServiceImpl implements CajaService {

    @Autowired
    private CajaRepository cajaRepository;

    @Override
    public List<Caja> listarCajasDisponibles() {
        return cajaRepository.findAll();
    }
}