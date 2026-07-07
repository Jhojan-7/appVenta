package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.Compra;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CompraRepository extends JpaRepository<Compra, Integer> {

    List<Compra> findByProveedor_IdProveedor(Integer idProveedor);

    @Query("SELECT COALESCE(SUM(c.montoTotal), 0) FROM Compra c")
    BigDecimal sumMontoTotal();

    @Query("SELECT COALESCE(SUM(c.igv), 0) FROM Compra c")
    BigDecimal sumIgv();

    @Query("SELECT COUNT(DISTINCT c.proveedor.idProveedor) FROM Compra c")
    Long countProveedoresDistintos();

    // Opcional: compras recientes
    List<Compra> findTop10ByOrderByFechaDesc();
}