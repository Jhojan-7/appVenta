package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.TurnoCaja;
import pe.edu.unasam.salesapp.entities.Venta;

import java.util.List;
import java.util.Optional;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Integer> {

    List<Venta> findByTurnoCaja(TurnoCaja turnoCaja);

    @Query("SELECT v FROM Venta v " +
            "LEFT JOIN FETCH v.detalles d " +
            "LEFT JOIN FETCH d.producto " +
            "LEFT JOIN FETCH v.cliente " +   // ← AGREGAR ESTA LÍNEA
            "WHERE v.idVenta = :id")
    Optional<Venta> findByIdConDetalles(@Param("id") Integer id);



    //  Carga las ventas del turno con cliente y detalles (para el historial)
    @Query("SELECT v FROM Venta v " +
            "LEFT JOIN FETCH v.cliente c " +
            "LEFT JOIN FETCH v.detalles d " +
            "LEFT JOIN FETCH d.producto " +
            "WHERE v.turnoCaja = :turnoCaja")
    List<Venta> findByTurnoCajaWithDetails(@Param("turnoCaja") TurnoCaja turnoCaja);



}