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
                    if (cliente.getDireccion() == null || cliente.getDireccion().trim().isEmpty()) {
                        clienteExistente.setDireccion("Sin especificar");
                    } else {
                        clienteExistente.setDireccion(cliente.getDireccion().trim());
                    }
                    if (cliente.getTipoDocumento() != null && cliente.getTipoDocumento().getIdTipoDocumento() != null) {
                        TipoDocumento td = new TipoDocumento();
                        td.setIdTipoDocumento(cliente.getTipoDocumento().getIdTipoDocumento());
                        clienteExistente.setTipoDocumento(td);
                    }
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
        return clientesRepository.findByNombresContainingIgnoreCaseOrApellidoPaternoContainingIgnoreCaseOrRazonSocialContainingIgnoreCase(
                nombre, nombre, nombre
        );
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
        if (cliente.getTipoDocumento() != null && cliente.getTipoDocumento().getIdTipoDocumento() != null) {
            TipoDocumento td = new TipoDocumento();
            td.setIdTipoDocumento(cliente.getTipoDocumento().getIdTipoDocumento());
            cliente.setTipoDocumento(td);
        }
    }
}