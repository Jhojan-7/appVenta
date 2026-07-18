package pe.edu.unasam.salesapp.services.impl;

import pe.edu.unasam.salesapp.entities.Cargos;
import pe.edu.unasam.salesapp.repository.CargosRepository;
import pe.edu.unasam.salesapp.services.CargosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CargosServiceImpl implements CargosService {

    private final CargosRepository cargosRepository;

    @Autowired
    public CargosServiceImpl(CargosRepository cargosRepository) {
        this.cargosRepository = cargosRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cargos> listarTodos() {
        return cargosRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Cargos buscarPorId(Integer id) {
        return cargosRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cargo con ID " + id + " no encontrado"));
    }

    @Override
    @Transactional
    public Cargos guardar(Cargos cargos) {
        cargos.setCargo(normalizar(cargos.getCargo()));
        Integer idCargo = cargos.getIdCargo() == null ? 0 : cargos.getIdCargo();
        if (cargosRepository.existsByCargoIgnoreCaseAndIdCargoNot(cargos.getCargo(), idCargo)) {
            throw new IllegalArgumentException("El cargo " + cargos.getCargo() + " ya se encuentra registrado.");
        }

        Cargos cargosToSave;

        if (cargos.getIdCargo() != null && cargos.getIdCargo() != 0) {
            Cargos existente = cargosRepository.findById(cargos.getIdCargo())
                    .orElseThrow(() -> new IllegalArgumentException("Cargo no encontrado"));

            existente.setCargo(cargos.getCargo());
            existente.setSueldo(cargos.getSueldo());

            cargosToSave = existente;
        } else {
            cargosToSave = cargos;
        }

        return cargosRepository.save(cargosToSave);
    }

    private String normalizar(String valor) {
        return valor == null ? null : valor.trim().replaceAll("\\s+", " ");
    }
}