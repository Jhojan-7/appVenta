package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.MovimientoCaja;
import java.util.List;

@Repository
public interface MovimientoCajaRepository extends JpaRepository<MovimientoCaja, Integer> {

    // Al usar TurnoCaja_IdTurnosCaja, Spring busca dentro del objeto TurnoCaja su atributo idTurnosCaja
    List<MovimientoCaja> findByTurnoCaja_IdTurnosCajaOrderByFechaDesc(Integer idTurnosCaja);
}