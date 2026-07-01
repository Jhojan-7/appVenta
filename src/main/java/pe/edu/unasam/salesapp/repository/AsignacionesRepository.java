package pe.edu.unasam.salesapp.repository;
import pe.edu.unasam.salesapp.entities.Asignaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
@Repository
public interface AsignacionesRepository extends JpaRepository<Asignaciones, Integer> {
    // Obtener la asignación activa actual de un colaborador
    Optional<Asignaciones> findFirstByColaboradorIdColaboradorAndFechaFinIsNull(Integer idColaborador);
    // Obtener la asignación más reciente (por fecha de ingreso descendente) de un colaborador
    Optional<Asignaciones> findFirstByColaboradorIdColaboradorOrderByFechaIngresoDesc(Integer idColaborador);
}
