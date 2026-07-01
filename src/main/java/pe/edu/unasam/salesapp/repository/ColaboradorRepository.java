package pe.edu.unasam.salesapp.repository;
import pe.edu.unasam.salesapp.entities.Colaborador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface ColaboradorRepository extends JpaRepository<Colaborador, Integer> {
    // Buscar colaborador por coincidencia parcial de DNI
    List<Colaborador> findByDniContaining(String dni);
    // Buscar colaborador por apellido paterno, materno o nombres (ignorando mayúsculas y minúsculas)
    List<Colaborador> findByApellidoPaternoContainingIgnoreCaseOrApellidoMaternoContainingIgnoreCaseOrNombresContainingIgnoreCase(String apellidoPaterno, String apellidoMaterno, String nombres);
}