package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.Venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Integer> {

    // Trae las ventas de un turno específico, de la más nueva a la más vieja
    List<Venta> findByTurnoCaja_IdTurnosCajaOrderByFechaDesc(Integer idTurnosCaja);

    // ========================================================================
    // MÓDULO DE REPORTES E INTELIGENCIA DE NEGOCIOS (BI)
    // ========================================================================

    // 1. KPI: Total recaudado en un rango de fechas
    @Query("SELECT SUM(v.montoTotal) FROM Venta v WHERE v.fecha BETWEEN :inicio AND :fin")
    BigDecimal sumarVentasPorRangoFechas(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    // 2. KPI: Total de unidades físicas vendidas
    @Query("SELECT SUM(dv.cantidad) FROM DetalleVenta dv JOIN dv.venta v WHERE v.fecha BETWEEN :inicio AND :fin")
    Integer contarUnidadesVendidasPorRango(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    // 3. GRÁFICO: Ventas agrupadas por categoría
    @Query("SELECT p.categoria.nombre, SUM(dv.subtotal) " +
            "FROM DetalleVenta dv JOIN dv.producto p JOIN dv.venta v " +
            "WHERE v.fecha BETWEEN :inicio AND :fin " +
            "GROUP BY p.categoria.nombre")
    List<Object[]> reporteVentasPorCategoria(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    // 4. RENDIMIENTO: Total y Cantidad de ventas por Tienda/Caja
    @Query("SELECT v.turnoCaja.caja.nombre, COUNT(v), SUM(v.montoTotal) " +
            "FROM Venta v WHERE v.fecha BETWEEN :inicio AND :fin " +
            "GROUP BY v.turnoCaja.caja.nombre")
    List<Object[]> reporteRendimientoPorCaja(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}