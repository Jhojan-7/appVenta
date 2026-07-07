package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.Proveedor;

import java.util.List;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> {

    // Excelente diseño del filtro de búsqueda para el gestor de proveedores
    List<Proveedor> findByRazonSocialContainingIgnoreCaseOrNumeroDocContainingIgnoreCase(
            String razonSocial, String numeroDoc);
}