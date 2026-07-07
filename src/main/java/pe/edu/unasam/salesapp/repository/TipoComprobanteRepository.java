package pe.edu.unasam.salesapp.repository;

import pe.edu.unasam.salesapp.entities.TipoComprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.TipoComprobante;
import java.util.List;

@Repository
public interface TipoComprobanteRepository extends JpaRepository<TipoComprobante, Integer> {
    // Hereda métodos para cargar el combo de tipos de comprobante (Boleta, Factura, etc.)

    // Agrupación para contar cuántas ventas están registradas bajo cada comprobante
    @Query(value = "SELECT tc.*, COUNT(v.id_venta) FROM tipo_comprobante tc " +
            "LEFT JOIN ventas v ON v.fk_id_tipo_comprobante = tc.id_tipo_comprobante " +
            "GROUP BY tc.id_tipo_comprobante", nativeQuery = true)
    List<Object[]> findAllWithVentasCount();
}