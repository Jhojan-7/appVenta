package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.VistaRendimientoProducto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReporteRepository extends JpaRepository<VistaRendimientoProducto, String> {

    // 1. Total Ventas (Suma de montos) en el rango de fechas personalizado
    @Query(value = "SELECT COALESCE(SUM(monto_venta), 0) FROM vista_rendimiento_productos WHERE fecha_venta BETWEEN :inicio AND :fin", nativeQuery = true)
    BigDecimal sumarVentasPorRango(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    // 2. Total Unidades Vendidas en el rango
    @Query(value = "SELECT COALESCE(SUM(unidades_vendidas), 0) FROM vista_rendimiento_productos WHERE fecha_venta BETWEEN :inicio AND :fin", nativeQuery = true)
    Integer sumarUnidadesPorRango(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    // 3. Productos Activos (Siempre lee el estado actual, no usa fechas)
    @Query(value = "SELECT COUNT(*) FROM vista_alerta_inventario WHERE stock > 0", nativeQuery = true)
    Integer contarProductosActivos();

    // 4. Cantidad de Alertas Críticas (Agotado o Bajo stock)
    @Query(value = "SELECT COUNT(*) FROM vista_alerta_inventario WHERE estado_alerta IN ('Bajo stock', 'Agotado')", nativeQuery = true)
    Integer contarAlertas();

    // 5. Gráfico de Barras: Ventas agrupadas por Categoría en el rango
    @Query(value = "SELECT categoria, COALESCE(SUM(monto_venta), 0) FROM vista_rendimiento_productos WHERE fecha_venta BETWEEN :inicio AND :fin GROUP BY categoria", nativeQuery = true)
    List<Object[]> ventasPorCategoria(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    // 6. Gráfico Circular: Distribución del Inventario actual
    @Query(value = "SELECT estado_alerta, COUNT(*) FROM vista_alerta_inventario GROUP BY estado_alerta", nativeQuery = true)
    List<Object[]> distribucionInventario();

    // 7. Tabla de Productos (CORREGIDA: Muestra TODOS los productos, sumando 0 si no hay ventas en el rango)
    @Query(value = "SELECT nombre_producto, categoria, " +
            "COALESCE(SUM(CASE WHEN fecha_venta BETWEEN :inicio AND :fin THEN monto_venta ELSE 0 END), 0) AS total_ventas, " +
            "stock, estado_producto " +
            "FROM vista_rendimiento_productos " +
            "GROUP BY id_producto, nombre_producto, categoria, stock, estado_producto " +
            "ORDER BY total_ventas DESC, stock ASC", nativeQuery = true)
    List<Object[]> tablaProductosPorRango(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);
}