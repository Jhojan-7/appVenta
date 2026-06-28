package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.EstadoProducto;

import java.util.List;

@Repository
public interface EstadoProductoRepository extends JpaRepository<EstadoProducto, Integer> {

    // Buscar estados por coincidencia de texto
    List<EstadoProducto> findByEstadoContainingIgnoreCase(String estado);
}