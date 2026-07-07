package pe.edu.unasam.salesapp.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.entities.Clientes;
import pe.edu.unasam.salesapp.entities.TipoDocumento;
import pe.edu.unasam.salesapp.repository.ClientesRepository;
import pe.edu.unasam.salesapp.services.ClientesService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClientesServiceImpl implements ClientesService {

    private final ClientesRepository clientesRepository;

    @Override
    public List<Clientes> listarTodos() {
        return clientesRepository.findAll();
    }

    @Override
    public Optional<Clientes> buscarPorId(Integer id) {
        return clientesRepository.findById(id);
    }

    @Override
    public Clientes guardar(Clientes cliente) {
        prepararYValidarCliente(cliente);
        return clientesRepository.save(cliente);
    }

    @Override
    public Clientes actualizar(Integer id, Clientes cliente) {
        return clientesRepository.findById(id)
                .map(clienteExistente -> {
                    clienteExistente.setNumeroDoc(cliente.getNumeroDoc());
                    clienteExistente.setRazonSocial(cliente.getRazonSocial());
                    clienteExistente.setApellidoPaterno(cliente.getApellidoPaterno());
                    clienteExistente.setApellidoMaterno(cliente.getApellidoMaterno());
                    clienteExistente.setNombres(cliente.getNombres());
                    clienteExistente.setCelular(cliente.getCelular());

                    // 1. Reutilizamos el método privado pasándole el clienteExistente
                    //    y los nuevos datos que queremos normalizar.
                    clienteExistente.setDireccion(cliente.getDireccion());
                    clienteExistente.setTipoDocumento(cliente.getTipoDocumento());
                    prepararYValidarCliente(clienteExistente);

                    return clientesRepository.save(clienteExistente);
                }).orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
    }

    @Override
    public void eliminar(Integer id) {
        clientesRepository.deleteById(id);
    }

    @Override
    public List<Clientes> buscarPorDocumento(String documento) {
        return clientesRepository.findByNumeroDoc(documento);
    }

    @Override
    public List<Clientes> buscarPorNombre(String nombre) {
        return clientesRepository.buscarPorCriterioGlobal(nombre);
    }
    @Override
    public Map<String, Long> obtenerEstadisticas() {
        long total = clientesRepository.count();
        long naturales = clientesRepository.countByTipoDocumento_IdTipoDocumento(1);
        long empresas  = clientesRepository.countByTipoDocumento_IdTipoDocumento(2);

        Map<String, Long> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("naturales", naturales);
        stats.put("empresas", empresas);
        return stats;
    }

    @Override
    public boolean existeDocumento(String documento) {
        return clientesRepository.existsByNumeroDoc(documento);
    }

    private void prepararYValidarCliente(Clientes cliente) {
        if (cliente.getDireccion() == null || cliente.getDireccion().trim().isEmpty()) {
            cliente.setDireccion("Sin especificar");
        } else {
            cliente.setDireccion(cliente.getDireccion().trim());
        }

        // Identificar dinámicamente el tipo de documento basándose en la longitud
        if (cliente.getNumeroDoc() != null) {
            int longitud = cliente.getNumeroDoc().trim().length();
            TipoDocumento td = new TipoDocumento();
            if (longitud == 11) {
                td.setIdTipoDocumento(2); // Empresa
                cliente.setNombres("");
                cliente.setApellidoPaterno("");
                cliente.setApellidoMaterno("");
            } else {
                td.setIdTipoDocumento(1); // Persona Natural
                cliente.setRazonSocial("");
            }
            cliente.setTipoDocumento(td);
        }
    }
}