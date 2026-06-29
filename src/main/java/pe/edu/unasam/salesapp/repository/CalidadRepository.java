package pe.edu.unasam.salesapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.salesapp.entities.Calidad;

import java.util.List;

@Repository
public interface CalidadRepository extends JpaRepository<Calidad, Integer> {

    List<Calidad> findByDescripcionContainingIgnoreCase(String descripcion);
    long countByIdCalidadProducto(Integer idCalidadProducto);

}