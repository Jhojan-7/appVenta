package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.TurnoCaja;
import java.util.Optional;

@Repository
public interface TurnoCajaRepository extends JpaRepository<TurnoCaja, Integer> {

    // Busca el turno que se encuentra abierto actualmente (donde fecha_cierre es NULL)
    @Query("SELECT t FROM TurnoCaja t WHERE t.fechaCierre IS NULL")
    Optional<TurnoCaja> findTurnoActivo();
}