package pe.edu.unasam.salesapp.repository;
import pe.edu.unasam.salesapp.entities.Cargos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface CargosRepository extends JpaRepository<Cargos, Integer> {
    boolean existsByCargoIgnoreCaseAndIdCargoNot(String cargo, Integer idCargo);
}
