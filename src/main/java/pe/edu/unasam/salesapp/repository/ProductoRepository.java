package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.Producto;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, String> {

    List<Producto> findByNombreProductoContainingIgnoreCase(String nombre);

    @Query("SELECT p.estadoProducto.idEstadoProducto, COUNT(p) FROM Producto p GROUP BY p.estadoProducto.idEstadoProducto")
    List<Object[]> contarPorEstado();

    @Query("SELECT p.categoria.idCategoria, COUNT(p) FROM Producto p GROUP BY p.categoria.idCategoria")
    List<Object[]> contarPorCategoria();

    @Query("SELECT p.calidadProducto.idCalidadProducto, COUNT(p) FROM Producto p GROUP BY p.calidadProducto.idCalidadProducto")
    List<Object[]> contarPorCalidad();
}