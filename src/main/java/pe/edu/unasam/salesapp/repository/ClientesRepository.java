package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.Clientes;
import java.util.List;

@Repository
public interface ClientesRepository extends JpaRepository<Clientes, Integer> {

    List<Clientes> findByNumeroDoc(String numeroDoc);

    // Reemplazamos el método largo confuso por este Query limpio
    @Query("SELECT c FROM Clientes c WHERE " +
            "LOWER(c.numeroDoc) LIKE LOWER(CONCAT('%', :criterio, '%')) OR " +
            "LOWER(c.nombres) LIKE LOWER(CONCAT('%', :criterio, '%')) OR " +
            "LOWER(c.apellidoPaterno) LIKE LOWER(CONCAT('%', :criterio, '%')) OR " +
            "LOWER(c.apellidoMaterno) LIKE LOWER(CONCAT('%', :criterio, '%')) OR " +
            "LOWER(c.razonSocial) LIKE LOWER(CONCAT('%', :criterio, '%')) OR " +
            "LOWER(c.celular) LIKE LOWER(CONCAT('%', :criterio, '%'))")
    List<Clientes> buscarPorCriterioGlobal(@Param("criterio") String criterio);

    long countByTipoDocumento_IdTipoDocumento(Integer idTipoDocumento);

    boolean existsByNumeroDoc(String numeroDoc);
}