package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.CategoriaProducto;
import java.util.List;

@Repository
public interface CategoriaProductoRepository extends JpaRepository<CategoriaProducto, Integer> {

    // ATENCIÓN AQUÍ: El método debe buscar por el atributo real de tu entidad (nombre)
    List<CategoriaProducto> findByNombreContainingIgnoreCase(String nombre);
}