package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.salesapp.entities.TipoComprobante;
import pe.edu.unasam.salesapp.repository.TipoComprobanteRepository;
import pe.edu.unasam.salesapp.services.TipoComprobanteService;

import java.util.List;

@Service
public class TipoComprobanteServiceImpl implements TipoComprobanteService {

    @Autowired
    private TipoComprobanteRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<TipoComprobante> listarTodos() {
        return repository.findAll();
    }
}