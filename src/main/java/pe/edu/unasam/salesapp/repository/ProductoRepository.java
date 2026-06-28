package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.Producto;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, String> {

    List<Producto> findByNombreProductoContainingIgnoreCase(String nombre);

    // Método requerido por CategoriaController
    long countByCategoria_IdCategoria(Integer idCategoria);

    // Método requerido por EstadoProductoController
    long countByEstadoProducto_IdEstadoProducto(Integer idEstadoProducto);

    // Método requerido por CalidadProductoController
    long countByCalidadProducto_IdCalidadProducto(Integer idCalidadProducto);
}