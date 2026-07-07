package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.DetalleCompra;

import java.util.List;

@Repository
public interface DetalleCompraRepository extends JpaRepository<DetalleCompra, Integer> {

    /**
     * Buscar todos los detalles de una compra específica
     */
    List<DetalleCompra> findByCompra_IdCompra(Integer idCompra);

    /**
     * Eliminar todos los detalles de una compra (útil al actualizar)
     */
    @Modifying
    @Query("DELETE FROM DetalleCompra d WHERE d.compra.idCompra = :idCompra")
    void deleteByCompra_IdCompra(Integer idCompra);

    /**
     * Contar cuántos detalles tiene una compra
     */
    @Query("SELECT COUNT(d) FROM DetalleCompra d WHERE d.compra.idCompra = :idCompra")
    Long countByCompra_IdCompra(Integer idCompra);

    /**
     * Buscar detalles por producto (útil para estadísticas)
     */
    List<DetalleCompra> findByProducto_IdProducto(String idProducto);

    /**
     * Obtener el total vendido de un producto (suma de cantidades)
     */
    @Query("SELECT COALESCE(SUM(d.cantidad), 0) FROM DetalleCompra d WHERE d.producto.idProducto = :idProducto")
    Integer sumCantidadByProducto(String idProducto);
}