package pe.edu.unasam.salesapp.services.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.unasam.salesapp.entities.Clientes;
import pe.edu.unasam.salesapp.repository.ClientesRepository;
import pe.edu.unasam.salesapp.services.ClientesService;

import java.util.List;
import java.util.Optional;

@Service
public class ClientesServiceImpl implements ClientesService {

    @Autowired
    private ClientesRepository clientesRepository;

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
                    clienteExistente.setDireccion(cliente.getDireccion());
                    clienteExistente.setCelular(cliente.getCelular());
                    clienteExistente.setFkIdTipoDocumento(cliente.getFkIdTipoDocumento());
                    return clientesRepository.save(clienteExistente);
                }).orElseThrow(() -> new RuntimeException("Cliente no encontrado con el ID: " + id));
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
    public java.util.Map<String, Long> obtenerEstadisticas() {
        long total = clientesRepository.count();
        long naturales = clientesRepository.countByFkIdTipoDocumento(1); // 1 = DNI
        long empresas = clientesRepository.countByFkIdTipoDocumento(2);  // 2 = RUC

        java.util.Map<String, Long> stats = new java.util.HashMap<>();
        stats.put("total", total);
        stats.put("naturales", naturales);
        stats.put("empresas", empresas);
        return stats;
    }

    @Override
    public boolean existeDocumento(String documento) {
        return clientesRepository.existsByNumeroDoc(documento);
    }
}