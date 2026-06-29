package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.Clientes;
import java.util.List;

@Repository
public interface ClientesRepository extends JpaRepository<Clientes, Integer> {

    List<Clientes> findByNumeroDoc(String numeroDoc);

    List<Clientes> findByNombresContainingIgnoreCaseOrApellidoPaternoContainingIgnoreCaseOrApellidoMaternoContainingIgnoreCaseOrRazonSocialContainingIgnoreCase(
            String nombres, String apellidoPaterno, String apellidoMaterno, String razonSocial
    );

    long countByTipoDocumento_IdTipoDocumento(Integer idTipoDocumento);

    boolean existsByNumeroDoc(String numeroDoc);
}