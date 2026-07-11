package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.MovimientoCaja;
import java.util.List;
import java.time.LocalDateTime;

@Repository
public interface MovimientoCajaRepository extends JpaRepository<MovimientoCaja, Integer> {

    // Al usar TurnoCaja_IdTurnosCaja, Spring busca dentro del objeto TurnoCaja su atributo idTurnosCaja
    List<MovimientoCaja> findByTurnoCaja_IdTurnosCajaOrderByFechaDesc(Integer idTurnosCaja);

    // Trae todos los movimientos dentro de un rango de fechas, del más reciente al más antiguo
    @Query("SELECT m FROM MovimientoCaja m WHERE m.fecha BETWEEN :inicio AND :fin ORDER BY m.fecha DESC")
    List<MovimientoCaja> buscarMovimientosPorRango(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}