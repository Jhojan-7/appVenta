package pe.edu.unasam.salesapp.repository;
import pe.edu.unasam.salesapp.entities.Colaborador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface ColaboradorRepository extends JpaRepository<Colaborador, Integer> {
    // Buscar colaborador por coincidencia parcial de DNI
    List<Colaborador> findByDniContaining(String dni);
    // Buscar colaborador por apellido paterno, materno o nombres (ignorando mayúsculas y minúsculas)
    List<Colaborador> findByApellidoPaternoContainingIgnoreCaseOrApellidoMaternoContainingIgnoreCaseOrNombresContainingIgnoreCase(String apellidoPaterno, String apellidoMaterno, String nombres);

    @Query("""
            SELECT COUNT(c) > 0
            FROM Colaborador c
            WHERE c.idColaborador <> :idColaborador
              AND LOWER(TRIM(c.dni)) = LOWER(TRIM(:dni))
            """)
    boolean existsByDniAndIdColaboradorNot(@Param("dni") String dni, @Param("idColaborador") Integer idColaborador);

    @Query("""
            SELECT COUNT(c) > 0
            FROM Colaborador c
            WHERE c.idColaborador <> :idColaborador
              AND LOWER(TRIM(c.nombres)) = LOWER(TRIM(:nombres))
              AND LOWER(TRIM(c.apellidoPaterno)) = LOWER(TRIM(:apellidoPaterno))
              AND LOWER(TRIM(c.apellidoMaterno)) = LOWER(TRIM(:apellidoMaterno))
            """)
    boolean existsByNombreCompletoAndIdColaboradorNot(@Param("nombres") String nombres,
                                                     @Param("apellidoPaterno") String apellidoPaterno,
                                                     @Param("apellidoMaterno") String apellidoMaterno,
                                                     @Param("idColaborador") Integer idColaborador);

    @Query("""
            SELECT COUNT(c) > 0
            FROM Colaborador c
            WHERE c.idColaborador <> :idColaborador
              AND LOWER(TRIM(c.celular)) = LOWER(TRIM(:celular))
            """)
    boolean existsByCelularAndIdColaboradorNot(@Param("celular") String celular, @Param("idColaborador") Integer idColaborador);
}
