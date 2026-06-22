package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.Clientes;
import java.util.List;

@Repository
public interface ClientesRepository extends JpaRepository<Clientes, Integer> {

    // Buscar por coincidencia exacta de documento (DNI o RUC)
    List<Clientes> findByNumeroDoc(String numeroDoc);

    // Buscar coincidencia en Personas Naturales o Jurídicas (Ignora mayúsculas/minúsculas)
    List<Clientes> findByNombresContainingIgnoreCaseOrApellidoPaternoContainingIgnoreCaseOrRazonSocialContainingIgnoreCase(
            String nombres, String apellidoPaterno, String razonSocial
    );
    // Contar cuántos clientes tienen un tipo de documento específico
    long countByFkIdTipoDocumento(Integer fkIdTipoDocumento);

    boolean existsByNumeroDoc(String numeroDoc);
}