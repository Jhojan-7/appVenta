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

    @Override
    @Transactional
    public Cargos eliminar(Integer id) {
        // 1. Buscamos el cargo y lo guardamos en una variable local
        Cargos existente = cargosRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se puede eliminar: Cargo no encontrado"));

        // 2. Lo eliminamos de la base de datos
        cargosRepository.delete(existente);

        // 3. Retornamos el objeto que acabamos de borrar para cumplir con tu interfaz
        return existente;
    }
}