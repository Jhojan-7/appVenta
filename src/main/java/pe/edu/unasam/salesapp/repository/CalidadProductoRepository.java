package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.CalidadProducto;

import java.util.List;

@Repository
public interface CalidadProductoRepository extends JpaRepository<CalidadProducto, Integer> {

    // Buscar calidades por coincidencia de descripción
    List<CalidadProducto> findByDescripcionContainingIgnoreCase(String descripcion);
}