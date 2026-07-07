package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.salesapp.entities.MetodoPago;
import pe.edu.unasam.salesapp.repository.MetodoPagoRepository;
import pe.edu.unasam.salesapp.services.MetodoPagoService;

import java.util.List;

@Service
public class MetodoPagoServiceImpl implements MetodoPagoService {

    @Autowired
    private MetodoPagoRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<MetodoPago> listarTodos() {
        return repository.findAll();
    }
}