package pe.edu.unasam.salesapp.repository;
import pe.edu.unasam.salesapp.entities.EstadosAsignacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface EstadosAsignacionRepository extends JpaRepository<EstadosAsignacion, Integer> {
}   