package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.TurnoCaja;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TurnoCajaRepository extends JpaRepository<TurnoCaja, Integer> {

    // Busca el turno que se encuentra abierto actualmente
    @Query("SELECT t FROM TurnoCaja t WHERE t.fechaCierre IS NULL")
    Optional<TurnoCaja> findTurnoActivo();

    // ========================================================================
    // MÓDULO DE REPORTES E INTELIGENCIA DE NEGOCIOS (BI)
    // ========================================================================

    // RENDIMIENTO: Obtener todos los turnos dentro de un rango de fechas
    @Query("SELECT t FROM TurnoCaja t WHERE t.fechaApertura >= :inicio AND t.fechaApertura <= :fin ORDER BY t.fechaApertura DESC")
    List<TurnoCaja> buscarTurnosPorRangoFechas(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}