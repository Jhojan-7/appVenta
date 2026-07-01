package pe.edu.unasam.salesapp.services.impl;
import pe.edu.unasam.salesapp.entities.EstadosAsignacion;
import pe.edu.unasam.salesapp.repository.EstadosAsignacionRepository;
import pe.edu.unasam.salesapp.services.EstadosAsignacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class EstadosAsignacionServiceImpl implements EstadosAsignacionService {
    private final EstadosAsignacionRepository estadosAsignacionRepository;
    @Autowired
    public EstadosAsignacionServiceImpl(EstadosAsignacionRepository estadosAsignacionRepository) {
        this.estadosAsignacionRepository = estadosAsignacionRepository;
    }
    @Override
    public List<EstadosAsignacion> listarTodos() {
        return estadosAsignacionRepository.findAll();
    }
    @Override
    public EstadosAsignacion buscarPorId(Integer id) {
        return estadosAsignacionRepository.findById(id).orElse(null);
    }
}   